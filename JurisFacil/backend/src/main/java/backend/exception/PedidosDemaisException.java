package backend.exception;

/** Muitos pedidos de novos termos em pouco tempo (HTTP 429). */
public class PedidosDemaisException extends RuntimeException {

    public PedidosDemaisException() {
        super("Você já enviou vários pedidos. Tente novamente mais tarde.");
    }
}
