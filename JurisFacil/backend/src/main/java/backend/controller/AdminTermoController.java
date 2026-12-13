package backend.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.exception.RecursoNaoEncontradoException;
import backend.model.Termo;
import backend.service.TermoService;

/**
 * Leitura completa para o painel administrativo, incluindo termos inativos.
 * Protegido por ROLE_ADMIN no SecurityConfig (não está na lista de rotas públicas).
 */
@RestController
@RequestMapping("/admin/termos")
public class AdminTermoController {

    private final TermoService termoService;

    public AdminTermoController(TermoService termoService) {
        this.termoService = termoService;
    }

    @GetMapping
    public List<Termo> listarTodos() {
        return termoService.listarTodos();
    }

    @GetMapping("/{id}/exemplos")
    public List<backend.dto.ExemploResponse> exemplos(@PathVariable Long id) throws RecursoNaoEncontradoException {
        return termoService.listarExemplosAdmin(id);
    }

    @GetMapping("/{id}")
    public Termo buscar(@PathVariable Long id) throws RecursoNaoEncontradoException {
        return termoService.buscarQualquer(id);
    }
}
