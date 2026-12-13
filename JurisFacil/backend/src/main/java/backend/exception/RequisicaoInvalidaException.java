package backend.exception;

/** Pedido inválido com uma mensagem que pode ser mostrada ao usuário (HTTP 400). */
public class RequisicaoInvalidaException extends RuntimeException {

    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
