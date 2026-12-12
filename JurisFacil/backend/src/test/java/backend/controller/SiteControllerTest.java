package backend.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import backend.exception.GlobalExceptionHandler;
import backend.exception.ImagemInvalidaException;
import backend.service.SiteService;

class SiteControllerTest {

    private SiteService siteService;
    private MockMvc mockMvc;

    @BeforeEach
    @SuppressWarnings("unused")
    void configurar() {
        siteService = mock(SiteService.class);
        mockMvc = MockMvcBuilders.standaloneSetup(new SiteController(siteService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void getSiteSemConfiguracaoRetornaNull() throws Exception {
        when(siteService.heroImagemUrl()).thenReturn(null);

        mockMvc.perform(get("/site"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.heroImagemUrl").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    void enviarHeroRetornaNovaUrl() throws Exception {
        when(siteService.trocarHero(any())).thenReturn("https://cdn/hero.png");

        mockMvc.perform(multipart("/site/imagem-hero")
                        .file(new MockMultipartFile("arquivo", "x.png", "image/png", new byte[] {1})))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.heroImagemUrl").value("https://cdn/hero.png"));
    }

    @Test
    void imagemInvalidaRetorna400ComMensagem() throws Exception {
        when(siteService.trocarHero(any())).thenThrow(new ImagemInvalidaException("Envie uma imagem JPEG, PNG ou WebP."));

        mockMvc.perform(multipart("/site/imagem-hero")
                        .file(new MockMultipartFile("arquivo", "x.txt", "text/plain", new byte[] {1})))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Envie uma imagem JPEG, PNG ou WebP."));
    }

    @Test
    void semArquivoRetorna400() throws Exception {
        mockMvc.perform(multipart("/site/imagem-hero"))
                .andExpect(status().isBadRequest());
    }
}
