package backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.CriarUsuarioRequest;
import backend.dto.RedefinirSenhaRequest;
import backend.dto.UsuarioResponse;
import backend.service.UsuarioService;
import jakarta.validation.Valid;

/** Usuários do painel. Exige ROLE_ADMIN; redefinir senha e remover exigem o master (conferido no serviço). */
@RestController
@RequestMapping("/admin/usuarios")
public class AdminUsuarioController {

    private final UsuarioService usuarioService;

    public AdminUsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioResponse> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody CriarUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(request));
    }

    @PostMapping("/{id}/senha")
    public UsuarioResponse redefinirSenha(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @Valid @RequestBody RedefinirSenhaRequest request) {
        return usuarioService.redefinirSenha(Long.valueOf(jwt.getSubject()), id, request.senhaProvisoria());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        usuarioService.remover(Long.valueOf(jwt.getSubject()), id);
        return ResponseEntity.noContent().build();
    }
}
