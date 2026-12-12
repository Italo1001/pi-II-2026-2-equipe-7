package backend.dto;

/** {@code trocarSenha}: o token é provisório e só serve para definir uma nova senha. */
public record LoginResponse(String token, AdministradorResponse administrador, boolean trocarSenha) {

    public LoginResponse(String token, AdministradorResponse administrador) {
        this(token, administrador, false);
    }
}
