package backend.controller;

import java.util.List;

import backend.dto.AreaDireitoComTermosDTO;
import backend.model.AreaDireito;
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
    private AreaDireitoService areaDireitoService;

    @BeforeEach
    @SuppressWarnings("unused")
    void configurar() {
        areaDireitoService = mock(AreaDireitoService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new AreaDireitoController(areaDireitoService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void listarAreasRetornaIdsENomesPersistidos() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        area.setNome("Direito Civil");
        when(areaDireitoService.listarAreas()).thenReturn(List.of(area));
        mockMvc.perform(get("/areas"))
                .andExpect(status().isOk())
                .andExpect(content().json("[{\"id\":4,\"nome\":\"Direito Civil\"}]"));
        verify(areaDireitoService).listarAreas();
    }

    @Test
    void listarAreasSemRegistrosRetornaListaVazia() throws Exception {
        when(areaDireitoService.listarAreas()).thenReturn(List.of());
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
        when(areaDireitoService.listarTermosPorArea(1L))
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
        when(areaDireitoService.listarTermosPorArea(99L))
                .thenThrow(new RecursoNaoEncontradoException(
                        "Área do Direito não encontrada com id 99"));

        mockMvc.perform(get("/areas/99/termos"))
                .andExpect(status().isNotFound());
    }

    @Test
    void criarAreaRetorna201() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(11L);
        area.setNome("Direito Digital");
        when(areaDireitoService.criar(any())).thenReturn(area);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/areas")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Direito Digital\"}"))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.id").value(11));
    }

    @Test
    void criarAreaComNomeVazioRetorna400() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/areas")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void renomearAreaInexistenteRetorna404() throws Exception {
        when(areaDireitoService.renomear(eq(99L), any()))
                .thenThrow(new RecursoNaoEncontradoException("Área do Direito não encontrada com id 99"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/areas/99")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Outro nome\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirAreaComTermosRetorna409() throws Exception {
        doThrow(new backend.exception.RecursoEmUsoException("Área possui termos vinculados."))
                .when(areaDireitoService).excluir(4L);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/areas/4"))
                .andExpect(status().isConflict())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.mensagem")
                        .value("Área possui termos vinculados."));
    }

    @Test
    void renomearComDescricao() throws Exception {
        AreaDireito area = new AreaDireito();
        area.setId(4L);
        area.setNome("Direito Civil");
        area.setDescricao("Família e contratos.");
        when(areaDireitoService.renomear(eq(4L), any())).thenReturn(area);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/areas/4")
                        .contentType(org.springframework.http.MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Direito Civil\",\"descricao\":\"Família e contratos.\"}"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath("$.descricao").value("Família e contratos."));
    }

    @Test
    void trocarImagemDeAreaInexistenteRetorna404() throws Exception {
        when(areaDireitoService.trocarImagem(eq(99L), any()))
                .thenThrow(new RecursoNaoEncontradoException("Área do Direito não encontrada com id 99"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/areas/99/imagem")
                        .file(new org.springframework.mock.web.MockMultipartFile("arquivo", "x.png", "image/png", new byte[] {1})))
                .andExpect(status().isNotFound());
    }

    @Test
    void arquivoMaiorQueOLimiteRetorna413() throws Exception {
        when(areaDireitoService.trocarImagem(eq(4L), any()))
                .thenThrow(new org.springframework.web.multipart.MaxUploadSizeExceededException(5L * 1024 * 1024));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/areas/4/imagem")
                        .file(new org.springframework.mock.web.MockMultipartFile("arquivo", "x.png", "image/png", new byte[] {1})))
                .andExpect(status().is(413));
    }

    @Test
    void multipartMalformadoRetorna400() throws Exception {
        when(areaDireitoService.trocarImagem(eq(4L), any()))
                .thenThrow(new org.springframework.web.multipart.MultipartException("corpo inválido"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart("/areas/4/imagem")
                        .file(new org.springframework.mock.web.MockMultipartFile("arquivo", "x.png", "image/png", new byte[] {1})))
                .andExpect(status().isBadRequest());
    }
}
