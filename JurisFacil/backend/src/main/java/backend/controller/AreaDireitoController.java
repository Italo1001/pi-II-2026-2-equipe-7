package backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;

import backend.dto.AreaDireitoComTermosDTO;
import backend.dto.AreaRequest;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.AreaDireito;
import backend.service.AreaDireitoService;

@RestController
@RequestMapping("/areas")
public class AreaDireitoController {
    private final AreaDireitoService areaDireitoService;

    public AreaDireitoController(AreaDireitoService areaDireitoService) {
        this.areaDireitoService = areaDireitoService;
    }

    // Rota 11 - Listar áreas
    @GetMapping
    public List<AreaDireito> listarAreas() {
        return areaDireitoService.listarAreas();
    }

    // Rota 12 - Filtrar por área
    @GetMapping("/{id}/termos")
    public ResponseEntity<AreaDireitoComTermosDTO> listarTermosPorArea(@PathVariable Long id)
            throws RecursoNaoEncontradoException {
        return ResponseEntity.ok(areaDireitoService.listarTermosPorArea(id));
    }

    // Criar, renomear e excluir área (somente administradores: rotas fora da lista pública)
    @PostMapping
    public ResponseEntity<AreaDireito> criar(@Valid @RequestBody AreaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(areaDireitoService.criar(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AreaDireito> renomear(@PathVariable Long id, @Valid @RequestBody AreaRequest request)
            throws RecursoNaoEncontradoException {
        return ResponseEntity.ok(areaDireitoService.renomear(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) throws RecursoNaoEncontradoException {
        areaDireitoService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // Trocar a imagem do cartão da área (somente administradores)
    @PostMapping(path = "/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<AreaDireito> trocarImagem(@PathVariable Long id, @RequestParam("arquivo") MultipartFile arquivo)
            throws RecursoNaoEncontradoException {
        return ResponseEntity.ok(areaDireitoService.trocarImagem(id, arquivo));
    }
}
