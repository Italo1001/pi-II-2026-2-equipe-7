package backend.exception;

/** Arquivo enviado não é uma imagem aceita (HTTP 400, com a mensagem para o administrador). */
public class ImagemInvalidaException extends RuntimeException {

    public ImagemInvalidaException(String mensagem) {
        super(mensagem);
    }
}
