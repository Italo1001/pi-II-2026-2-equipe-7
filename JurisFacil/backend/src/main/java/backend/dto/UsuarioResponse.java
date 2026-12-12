package backend.dto;

import backend.model.Administrador;

/** Dados públicos de um usuário do painel (nunca a senha). */
public record UsuarioResponse(Long id, String nome, String email, boolean master, boolean trocarSenha) {

    public static UsuarioResponse de(Administrador a) {
        return new UsuarioResponse(a.getId(), a.getNome(), a.getEmail(), a.isMaster(), a.isTrocarSenha());
    }
}
