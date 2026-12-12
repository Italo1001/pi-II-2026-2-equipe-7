package backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.NotificacaoRequest;
import backend.dto.NotificacaoResponse;
import backend.dto.SolicitacaoRequest;
import backend.dto.SolicitacaoResponse;
import backend.dto.StatusSolicitacaoRequest;
import backend.exception.RecursoNaoEncontradoException;
import backend.service.NotificacaoService;
import backend.service.SolicitacaoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

/**
 * POST /solicitacoes é público (visitante pede um termo). O restante exige ROLE_ADMIN;
 * /admin/notificacoes exige também ser o master (conferido no serviço).
 */
@RestController
public class SolicitacaoController {

    private final SolicitacaoService solicitacaoService;
    private final NotificacaoService notificacaoService;

    public SolicitacaoController(SolicitacaoService solicitacaoService, NotificacaoService notificacaoService) {
        this.solicitacaoService = solicitacaoService;
        this.notificacaoService = notificacaoService;
    }

    @PostMapping("/solicitacoes")
    public ResponseEntity<Void> pedir(@Valid @RequestBody SolicitacaoRequest request, HttpServletRequest http) {
        solicitacaoService.registrar(request, http.getRemoteAddr());
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/admin/solicitacoes")
    public List<SolicitacaoResponse> listar() {
        return solicitacaoService.listar();
    }

    @PatchMapping("/admin/solicitacoes/{id}")
    public SolicitacaoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody StatusSolicitacaoRequest request)
            throws RecursoNaoEncontradoException {
        return solicitacaoService.alterarStatus(id, request.status());
    }

    @DeleteMapping("/admin/solicitacoes/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) throws RecursoNaoEncontradoException {
        solicitacaoService.apagar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/notificacoes")
    public NotificacaoResponse consultarNotificacoes(@AuthenticationPrincipal Jwt jwt) {
        return notificacaoService.consultar(Long.valueOf(jwt.getSubject()));
    }

    @PutMapping("/admin/notificacoes")
    public NotificacaoResponse alterarNotificacoes(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody NotificacaoRequest request) {
        return notificacaoService.alterar(Long.valueOf(jwt.getSubject()), request.email());
    }

    @PostMapping("/admin/notificacoes/teste")
    public ResponseEntity<Void> enviarTeste(@AuthenticationPrincipal Jwt jwt) throws RecursoNaoEncontradoException {
        notificacaoService.enviarTeste(Long.valueOf(jwt.getSubject()));
        return ResponseEntity.noContent().build();
    }
}
