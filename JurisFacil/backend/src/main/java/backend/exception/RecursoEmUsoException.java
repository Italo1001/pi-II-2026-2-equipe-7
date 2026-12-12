package backend.exception;

/** O recurso não pode ser excluído porque outros registros dependem dele (HTTP 409). */
public class RecursoEmUsoException extends RuntimeException {

    public RecursoEmUsoException(String mensagem) {
        super(mensagem);
    }
}
