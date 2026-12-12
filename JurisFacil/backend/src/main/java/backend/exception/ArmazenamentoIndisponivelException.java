package backend.exception;

import org.springframework.http.HttpStatus;

/** O envio de imagens não está configurado (503) ou o Storage falhou (502). */
public class ArmazenamentoIndisponivelException extends RuntimeException {

    private final HttpStatus status;

    public ArmazenamentoIndisponivelException(HttpStatus status, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
