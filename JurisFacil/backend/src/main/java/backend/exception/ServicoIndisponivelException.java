package backend.exception;

import org.springframework.http.HttpStatus;

/** Um serviço externo (ex.: envio de e-mail) não está configurado (503) ou falhou (502). */
public class ServicoIndisponivelException extends RuntimeException {

    private final HttpStatus status;

    public ServicoIndisponivelException(HttpStatus status, String mensagem, Throwable causa) {
        super(mensagem, causa);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
