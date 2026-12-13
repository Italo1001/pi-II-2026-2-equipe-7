package backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import backend.exception.ServicoIndisponivelException;

class NotificadorEmailTest {

    private static final String RESEND = "https://api.resend.com/emails";

    private NotificadorEmail notificador(String chave, RestClient.Builder builder) {
        // Runnable::run: o envio acontece na hora, para o teste conferir a requisição.
        return new NotificadorEmail(chave, "JurisFácil <avisos@example.test>", "https://site.example", builder, Runnable::run);
    }

    @Test
    void avisoDeNovoPedidoVaiPeloResendComOTermoEOComentario() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo(RESEND)).andExpect(method(HttpMethod.POST))
            .andExpect(header("Authorization", "Bearer re_teste"))
            .andExpect(jsonPath("$.from").value("JurisFácil <avisos@example.test>"))
            .andExpect(jsonPath("$.to[0]").value("master@example.test"))
            .andExpect(jsonPath("$.subject").value("Pedido de novo termo: Anticrese"))
            .andExpect(jsonPath("$.text").value(Matchers.allOf(
                Matchers.containsString("Anticrese"), Matchers.containsString("Vi num contrato"),
                Matchers.containsString("https://site.example/admin/previa/pedidos"))))
            .andRespond(withSuccess("{\"id\":\"1\"}", MediaType.APPLICATION_JSON));

        notificador("re_teste", builder).avisarNovoPedido("master@example.test", "Anticrese", "Vi num contrato");
        servidor.verify();
    }

    @Test
    void assuntoNuncaLevaQuebraDeLinha() {
        assertEquals("Pedido de novo termo: A Bcc: x", NotificadorEmail.assunto("A\r\nBcc: x"));
    }

    @Test
    void falhaDoResendNaoAtrapalhaOVisitante() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo(RESEND)).andRespond(withServerError());

        notificador("re_teste", builder).avisarNovoPedido("master@example.test", "Anticrese", null);
        servidor.verify();
    }

    @Test
    void semChaveNaoEnviaEOTesteAvisaQueNaoEstaConfigurado() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        NotificadorEmail semChave = notificador("", builder);

        semChave.avisarNovoPedido("master@example.test", "Anticrese", null);
        ServicoIndisponivelException erro = assertThrows(ServicoIndisponivelException.class,
            () -> semChave.enviarTeste("master@example.test"));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, erro.getStatus());
        servidor.verify();
    }

    @Test
    void testeComFalhaDoResendRetornaErroParaOMaster() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer servidor = MockRestServiceServer.bindTo(builder).build();
        servidor.expect(requestTo(RESEND)).andRespond(withServerError());

        ServicoIndisponivelException erro = assertThrows(ServicoIndisponivelException.class,
            () -> notificador("re_teste", builder).enviarTeste("master@example.test"));
        assertEquals(HttpStatus.BAD_GATEWAY, erro.getStatus());
    }
}
