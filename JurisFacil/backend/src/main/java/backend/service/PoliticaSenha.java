package backend.service;

import java.nio.charset.StandardCharsets;

import backend.exception.RequisicaoInvalidaException;

/** Regra única de senha do painel: 12 caracteres ou mais e até 72 bytes (limite do BCrypt). */
public final class PoliticaSenha {

    public static final int TAMANHO_MINIMO = 12;
    public static final int BYTES_MAXIMOS = 72;

    private PoliticaSenha() {
    }

    public static void validar(String senha) {
        if (senha == null || senha.length() < TAMANHO_MINIMO) {
            throw new RequisicaoInvalidaException("A senha deve ter pelo menos " + TAMANHO_MINIMO + " caracteres.");
        }
        if (senha.getBytes(StandardCharsets.UTF_8).length > BYTES_MAXIMOS) {
            throw new RequisicaoInvalidaException("A senha é longa demais.");
        }
    }
}
