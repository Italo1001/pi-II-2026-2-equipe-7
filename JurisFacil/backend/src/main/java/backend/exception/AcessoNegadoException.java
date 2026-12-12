package backend.exception;

/** O usuário está autenticado, mas não pode fazer esta operação (HTTP 403). */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}
