package backend.exception;

public class LoginBloqueadoException extends RuntimeException {

    private final long segundosParaNovaTentativa;

    public LoginBloqueadoException(long segundosParaNovaTentativa) {
        super("Muitas tentativas de login. Tente novamente mais tarde.");
        this.segundosParaNovaTentativa = segundosParaNovaTentativa;
    }

    public long getSegundosParaNovaTentativa() {
        return segundosParaNovaTentativa;
    }
}
