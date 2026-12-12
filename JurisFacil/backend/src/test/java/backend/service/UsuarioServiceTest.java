package backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import backend.dto.CriarUsuarioRequest;
import backend.exception.AcessoNegadoException;
import backend.exception.RecursoEmUsoException;
import backend.exception.RequisicaoInvalidaException;
import backend.model.Administrador;
import backend.repository.AdministradorRepository;

class UsuarioServiceTest {

    private final AdministradorRepository repository = mock(AdministradorRepository.class);
    private final PasswordEncoder encoder = mock(PasswordEncoder.class);
    private final UsuarioService service = new UsuarioService(repository, encoder);

    private Administrador admin(long id, boolean master) {
        Administrador a = new Administrador();
        a.setId(id);
        a.setNome("Admin " + id);
        a.setEmail("admin" + id + "@jurisfacil.com");
        a.setMaster(master);
        return a;
    }

    @Test
    void criarUsuarioExigeTrocaDeSenhaENormalizaEmail() {
        when(repository.findByEmailIgnoreCase("nova@jurisfacil.com")).thenReturn(Optional.empty());
        when(encoder.encode("senha-provisoria-123")).thenReturn("$2a$hash");
        when(repository.save(any(Administrador.class))).thenAnswer(inv -> inv.getArgument(0));

        var criado = service.criar(new CriarUsuarioRequest(" Nova ", " Nova@JurisFacil.com ", "senha-provisoria-123"));

        assertEquals("nova@jurisfacil.com", criado.email());
        assertTrue(criado.trocarSenha());
        assertEquals(false, criado.master());
    }

    @Test
    void criarComEmailExistenteRetornaConflito() {
        when(repository.findByEmailIgnoreCase("admin1@jurisfacil.com")).thenReturn(Optional.of(admin(1, true)));

        RecursoEmUsoException ex = assertThrows(RecursoEmUsoException.class,
                () -> service.criar(new CriarUsuarioRequest("X", "ADMIN1@jurisfacil.com", "senha-provisoria-123")));
        assertEquals("Já existe um usuário com esse e-mail.", ex.getMessage());
    }

    @Test
    void criarComSenhaCurtaRecusa() {
        when(repository.findByEmailIgnoreCase(any())).thenReturn(Optional.empty());

        assertThrows(RequisicaoInvalidaException.class,
                () -> service.criar(new CriarUsuarioRequest("X", "x@jurisfacil.com", "curta")));
    }

    @Test
    void somenteMasterRedefineSenha() {
        when(repository.findById(2L)).thenReturn(Optional.of(admin(2, false)));
        when(repository.findById(3L)).thenReturn(Optional.of(admin(3, false)));

        assertThrows(AcessoNegadoException.class, () -> service.redefinirSenha(2L, 3L, "senha-provisoria-123"));
        verify(repository, never()).save(any());
    }

    @Test
    void masterRedefineSenhaEEncerraSessoes() {
        Administrador alvo = admin(3, false);
        when(repository.findById(1L)).thenReturn(Optional.of(admin(1, true)));
        when(repository.findById(3L)).thenReturn(Optional.of(alvo));
        when(encoder.encode("senha-provisoria-123")).thenReturn("$2a$novo");

        service.redefinirSenha(1L, 3L, "senha-provisoria-123");

        assertEquals("$2a$novo", alvo.getSenha());
        assertTrue(alvo.isTrocarSenha());
        assertNotNull(alvo.getSenhaAlteradaEm());
    }

    @Test
    void masterNaoRemoveASiMesmo() {
        when(repository.findById(1L)).thenReturn(Optional.of(admin(1, true)));

        assertThrows(RequisicaoInvalidaException.class, () -> service.remover(1L, 1L));
        verify(repository, never()).delete(any());
    }

    @Test
    void adminComumNaoRemove() {
        when(repository.findById(2L)).thenReturn(Optional.of(admin(2, false)));

        assertThrows(AcessoNegadoException.class, () -> service.remover(2L, 3L));
    }

    @Test
    void masterRemoveOutroUsuario() {
        Administrador alvo = admin(3, false);
        when(repository.findById(1L)).thenReturn(Optional.of(admin(1, true)));
        when(repository.findById(3L)).thenReturn(Optional.of(alvo));

        service.remover(1L, 3L);

        verify(repository).delete(alvo);
    }

    @Test
    void masterNaoRedefineSenhaDeOutroMaster() {
        when(repository.findById(1L)).thenReturn(Optional.of(admin(1, true)));
        when(repository.findById(9L)).thenReturn(Optional.of(admin(9, true)));

        assertThrows(RequisicaoInvalidaException.class, () -> service.redefinirSenha(1L, 9L, "senha-provisoria-123"));
        verify(repository, never()).save(any());
    }

    @Test
    void masterNaoRemoveOutroMaster() {
        when(repository.findById(1L)).thenReturn(Optional.of(admin(1, true)));
        when(repository.findById(9L)).thenReturn(Optional.of(admin(9, true)));

        assertThrows(RequisicaoInvalidaException.class, () -> service.remover(1L, 9L));
        verify(repository, never()).delete(any());
    }
}
