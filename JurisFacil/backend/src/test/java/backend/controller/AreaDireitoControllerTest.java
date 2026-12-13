package backend.controller;

import java.util.List;

import backend.dto.AreaDireitoComTermosDTO;
import backend.service.AreaDireitoService;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import backend.exception.GlobalExceptionHandler;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.AreaDireito;
import backend.model.Termo;

class AreaDireitoControllerTest {

    private MockMvc mockMvc;
    private AreaDireitoService AreaDireitoService;

    @BeforeEach
    @SuppressWarnings("unused")
    void configurar() {
        AreaDireitoService = mock(AreaDireitoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AreaDireitoController(AreaDireitoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listarAreasRetornaIdsENomesPersistidos() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        area.setNome("Direito Civil");
        when(AreaDireitoService.listarAreas()).thenReturn(List.of(area));
        mockMvc.perform(get("/areas"))
                .andExpect(status().isOk())
                .andExpect(content().json("[{\"id\":4,\"nome\":\"Direito Civil\"}]"));
        verify(AreaDireitoService).listarAreas();
    }

    @Test
    void listarAreasSemRegistrosRetornaListaVazia() throws Exception {
        when(AreaDireitoService.listarAreas()).thenReturn(List.of());
        mockMvc.perform(get("/areas")).andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void listarTermosPorAreaRetornaAreaETermos() throws Exception {
        Termo termo = new Termo();
        termo.setId(8L);
        termo.setNome("Dano Moral");
        termo.setSignificado("Lesão a direitos da personalidade.");
        AreaDireito area = new AreaDireito();
        area.setId(1L);
        area.setNome("Direito Civil");
        termo.setAreaDireito(area);
        when(AreaDireitoService.listarTermosPorArea(1L))
                .thenReturn(new AreaDireitoComTermosDTO(1L, "Direito Civil", List.of(termo)));

        mockMvc.perform(get("/areas/1/termos"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {
                          "id": 1,
                          "nome": "Direito Civil",
                          "termos": [{
                            "id": 8,
                            "nome": "Dano Moral",
                            "significado": "Lesão a direitos da personalidade.",
                            "area": "Direito Civil"
                          }]
                        }
                        """));
    }

    @Test
    void listarTermosPorAreaInexistenteRetornaNotFound() throws Exception {
        when(AreaDireitoService.listarTermosPorArea(99L))
                .thenThrow(new RecursoNaoEncontradoException(
                        "Área do Direito não encontrada com id 99"));

        mockMvc.perform(get("/areas/99/termos"))
                .andExpect(status().isNotFound());
    }
}
