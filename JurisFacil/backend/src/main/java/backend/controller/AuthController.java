package backend.controller;

import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.LoginRequest;
import backend.dto.LoginResponse;
import backend.dto.TrocaSenhaRequest;
import backend.service.AuthService;
import backend.service.LoginAttemptLimiter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final LoginAttemptLimiter loginAttemptLimiter;

    public AuthController(AuthService authService, LoginAttemptLimiter loginAttemptLimiter) {
        this.authService = authService;
        this.loginAttemptLimiter = loginAttemptLimiter;
    }

    // Rota 06 - Login administrativo
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        // O IP real chega pelo proxy (server.forward-headers-strategy em application.properties).
        String ip = httpRequest.getRemoteAddr();
        String email = request.email().trim().toLowerCase(Locale.ROOT);

        // Reserva antes de conferir a senha: requisições em paralelo não furam o limite.
        loginAttemptLimiter.reservarTentativa(ip, email);
        LoginResponse resposta = authService.login(request);
        loginAttemptLimiter.registrarSucesso(ip, email);
        return ResponseEntity.ok(resposta);
    }

    // Trocar a própria senha (também a provisória do primeiro acesso)
    @PutMapping("/senha")
    public ResponseEntity<LoginResponse> trocarSenha(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TrocaSenhaRequest request,
            HttpServletRequest httpRequest) {
        // Mesmo limite do login: impede adivinhar a senha atual com um token roubado.
        String chave = "senha:" + jwt.getSubject();
        String ip = httpRequest.getRemoteAddr();
        loginAttemptLimiter.reservarTentativa(ip, chave);
        LoginResponse resposta = authService.trocarSenha(Long.valueOf(jwt.getSubject()), request);
        loginAttemptLimiter.registrarSucesso(ip, chave);
        return ResponseEntity.ok(resposta);
    }
}
