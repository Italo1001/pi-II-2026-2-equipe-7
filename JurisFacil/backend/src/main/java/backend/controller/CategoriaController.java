package backend.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import backend.dto.NomeRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import backend.dto.CategoriaComTermosDTO;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.Categoria;
import backend.service.CategoriaService;

@RestController
@RequestMapping("/categorias")
public class CategoriaController {

    private final CategoriaService categoriaService;

    public CategoriaController(CategoriaService categoriaService) {
        this.categoriaService = categoriaService;
    }

    // Rota 04 - Listar categorias
    @GetMapping
    public List<Categoria> listarCategorias() {
        return categoriaService.listarCategorias();
    }

    // Rota 05 - Filtrar por categoria
    @GetMapping("/{id}/termos")
    public ResponseEntity<CategoriaComTermosDTO> listarTermosPorCategoria(@PathVariable Long id)
            throws RecursoNaoEncontradoException {
        return ResponseEntity.ok(categoriaService.listarTermosPorCategoriaComDTO(id));
    }

    // Criar, renomear e excluir categoria (somente administradores: rotas fora da lista pública)
    @PostMapping
    public ResponseEntity<Categoria> criar(@Valid @RequestBody NomeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(categoriaService.criar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Categoria> renomear(@PathVariable Long id, @Valid @RequestBody NomeRequest request)
            throws RecursoNaoEncontradoException {
        return ResponseEntity.ok(categoriaService.renomear(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) throws RecursoNaoEncontradoException {
        categoriaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
