package backend.exception;

import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

class GlobalExceptionHandlerTest {

    @Test
    void visitanteQueDesistiuNaoViraErro500() {
        // O navegador fechou a conexão antes da resposta: não há a quem responder.
        assertNull(new GlobalExceptionHandler().tratarConexaoEncerrada(
                new AsyncRequestNotUsableException("Broken pipe"), new MockHttpServletRequest("GET", "/termos")));
    }
}
