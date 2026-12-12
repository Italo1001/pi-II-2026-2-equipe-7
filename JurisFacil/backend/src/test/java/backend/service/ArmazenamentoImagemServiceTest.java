package backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import backend.exception.ArmazenamentoIndisponivelException;
import backend.exception.ImagemInvalidaException;

class ArmazenamentoImagemServiceTest {

    private static final byte[] PNG = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
    private static final String URL = "https://projeto.supabase.co";

    @Test
    void rejeitaConteudoQueNaoEImagem() {
        ArmazenamentoImagemService service = new ArmazenamentoImagemService(URL, "chave", "bucket", RestClient.builder());
        MockMultipartFile falso = new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg",
                "<html><script>alert(1)</script></html>".getBytes());

        assertThrows(ImagemInvalidaException.class, () -> service.enviar(falso, "areas"));
    }

    @Test
    void rejeitaTipoNaoPermitido() {
        ArmazenamentoImagemService service = new ArmazenamentoImagemService(URL, "chave", "bucket", RestClient.builder());
        MockMultipartFile svg = new MockMultipartFile("arquivo", "x.svg", "image/svg+xml", "<svg/>".getBytes());

        assertThrows(ImagemInvalidaException.class, () -> service.enviar(svg, "areas"));
    }

    @Test
    void rejeitaArquivoVazio() {
        ArmazenamentoImagemService service = new ArmazenamentoImagemService(URL, "chave", "bucket", RestClient.builder());
        MockMultipartFile vazio = new MockMultipartFile("arquivo", "x.png", "image/png", new byte[0]);

        assertThrows(ImagemInvalidaException.class, () -> service.enviar(vazio, "areas"));
    }

    @Test
    void semConfiguracaoLanca503() {
        ArmazenamentoImagemService service = new ArmazenamentoImagemService("", "", "bucket", RestClient.builder());
        MockMultipartFile png = new MockMultipartFile("arquivo", "x.png", "image/png", PNG);

        ArmazenamentoIndisponivelException ex =
                assertThrows(ArmazenamentoIndisponivelException.class, () -> service.enviar(png, "areas"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
    }

    @Test
    void aceitaPngEMontaUrlPublica() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer chave"))
                .andRespond(withSuccess());
        ArmazenamentoImagemService service = new ArmazenamentoImagemService(URL, "chave", "bucket", builder);

        String url = service.enviar(new MockMultipartFile("arquivo", "x.png", "image/png", PNG), "areas");

        servidor.verify();
        org.junit.jupiter.api.Assertions.assertTrue(
                url.matches("https://projeto\\.supabase\\.co/storage/v1/object/public/bucket/areas/[0-9a-f-]{36}\\.png"), url);
    }

    @Test
    void falhaDoStorageLanca502() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo(org.hamcrest.Matchers.startsWith(URL + "/storage/v1/object/bucket/hero/")))
                .andRespond(withServerError());
        ArmazenamentoImagemService service = new ArmazenamentoImagemService(URL, "chave", "bucket", builder);

        ArmazenamentoIndisponivelException ex = assertThrows(ArmazenamentoIndisponivelException.class,
                () -> service.enviar(new MockMultipartFile("arquivo", "x.png", "image/png", PNG), "hero"));
        assertEquals(HttpStatus.BAD_GATEWAY, ex.getStatus());
    }
}
