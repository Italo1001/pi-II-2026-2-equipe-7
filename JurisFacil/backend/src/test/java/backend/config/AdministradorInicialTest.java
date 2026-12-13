package backend.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import backend.model.Administrador;
import backend.repository.AdministradorRepository;

class AdministradorInicialTest {

    private final AdministradorRepository repository = mock(AdministradorRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);

    @Test
    void semVariaveisNaoFazNada() {
        new AdministradorInicial(repository, passwordEncoder, "", "Admin", "").run(null);

        verify(repository, never()).save(any());
    }

    @Test
    void criaAdministradorComSenhaCriptografada() {
        when(repository.findByEmailIgnoreCase("admin@jurisfacil.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("uma-senha-bem-longa")).thenReturn("$2a$10$hash");

        new AdministradorInicial(repository, passwordEncoder, " Admin@JurisFacil.com ", "Admin", "uma-senha-bem-longa")
            .run(null);

        ArgumentCaptor<Administrador> salvo = ArgumentCaptor.forClass(Administrador.class);
        verify(repository).save(salvo.capture());
        assertEquals("admin@jurisfacil.com", salvo.getValue().getEmail());
        assertEquals("$2a$10$hash", salvo.getValue().getSenha());
    }

    @Test
    void naoAlteraContaExistente() {
        when(repository.findByEmailIgnoreCase("admin@jurisfacil.com")).thenReturn(Optional.of(new Administrador()));

        new AdministradorInicial(repository, passwordEncoder, "admin@jurisfacil.com", "Admin", "uma-senha-bem-longa")
            .run(null);

        verify(repository, never()).save(any());
    }

    @Test
    void recusaSenhaCurta() {
        AdministradorInicial inicial =
            new AdministradorInicial(repository, passwordEncoder, "admin@jurisfacil.com", "Admin", "curta");

        assertThrows(IllegalStateException.class, () -> inicial.run(null));
    }

    @Test
    void recusaSenhaAcimaDe72BytesMesmoComMenosDe72Caracteres() {
        String senha = "ç".repeat(40); // 40 caracteres, 80 bytes em UTF-8
        AdministradorInicial inicial =
            new AdministradorInicial(repository, passwordEncoder, "admin@jurisfacil.com", "Admin", senha);

        assertThrows(IllegalStateException.class, () -> inicial.run(null));
    }

    @Test
    void naoCriaSegundoMasterQuandoJaExisteUm() {
        when(repository.findByEmailIgnoreCase("novo@jurisfacil.com")).thenReturn(Optional.empty());
        when(repository.existsByMasterTrue()).thenReturn(true);
        when(passwordEncoder.encode("uma-senha-bem-longa")).thenReturn("$2a$10$hash");

        new AdministradorInicial(repository, passwordEncoder, "novo@jurisfacil.com", "Novo", "uma-senha-bem-longa").run(null);

        ArgumentCaptor<Administrador> salvo = ArgumentCaptor.forClass(Administrador.class);
        verify(repository).save(salvo.capture());
        assertEquals(false, salvo.getValue().isMaster());
    }
}
