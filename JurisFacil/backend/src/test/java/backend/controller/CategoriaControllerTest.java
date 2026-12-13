package backend.controller;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import backend.dto.CategoriaComTermosDTO;
import backend.exception.GlobalExceptionHandler;
import backend.exception.RecursoNaoEncontradoException;
import backend.service.CategoriaService;

class CategoriaControllerTest {

    private CategoriaService categoriaService;
    private MockMvc mockMvc;

    @BeforeEach
    @SuppressWarnings("unused")
    void configurar() {
        categoriaService = mock(CategoriaService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new CategoriaController(categoriaService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listarTermosPorCategoriaRetornaCategoriaComTermos() throws Exception {
        when(categoriaService.listarTermosPorCategoriaComDTO(1L))
                .thenReturn(new CategoriaComTermosDTO(1L, "Contratos", List.of()));

        mockMvc.perform(get("/categorias/1/termos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nome").value("Contratos"))
                .andExpect(jsonPath("$.termos").isArray());
    }

    @Test
    void listarTermosPorCategoriaInexistenteRetornaNotFound() throws Exception {
        when(categoriaService.listarTermosPorCategoriaComDTO(99L))
                .thenThrow(new RecursoNaoEncontradoException("Categoria não encontrada com id 99"));

        mockMvc.perform(get("/categorias/99/termos"))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirCategoriaComTermosRetorna409() throws Exception {
        org.mockito.Mockito.doThrow(new backend.exception.RecursoEmUsoException("Categoria possui termos vinculados."))
                .when(categoriaService).excluir(1L);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/categorias/1"))
                .andExpect(status().isConflict());
    }

    @Test
    void excluirCategoriaSemTermosRetorna204() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/categorias/2"))
                .andExpect(status().isNoContent());
    }
}
