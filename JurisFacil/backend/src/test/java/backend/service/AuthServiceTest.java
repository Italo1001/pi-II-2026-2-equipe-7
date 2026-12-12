package backend.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import backend.dto.LoginRequest;
import backend.exception.CredenciaisInvalidasException;
import backend.model.Administrador;
import backend.repository.AdministradorRepository;

class AuthServiceTest {

    @Test
    void loginValidoRetornaTokenEInformacoesPublicasDoAdministrador() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, jwtEncoder, Duration.ofHours(1));

        Administrador administrador = new Administrador();
        administrador.setId(7L);
        administrador.setNome("Administradora");
        administrador.setEmail("admin@jurisfacil.com");
        administrador.setSenha("$2a$10$hash");

        when(repository.findByEmailIgnoreCase("admin@jurisfacil.com")).thenReturn(Optional.of(administrador));
        when(passwordEncoder.matches("senha-segura", administrador.getSenha())).thenReturn(true);
        when(jwtEncoder.encode(any())).thenReturn(
            Jwt.withTokenValue("token-assinado")
                .header("alg", "HS256")
                .claim("sub", "7")
                .build()
        );

        var resposta = authService.login(new LoginRequest(" Admin@JurisFacil.com ", "senha-segura"));

        assertEquals("token-assinado", resposta.token());
        assertEquals(7L, resposta.administrador().id());
        assertEquals("Administradora", resposta.administrador().nome());
        assertEquals("admin@jurisfacil.com", resposta.administrador().email());
        verify(passwordEncoder).matches("senha-segura", "$2a$10$hash");
    }

    @Test
    void loginComSenhaIncorretaRejeitaCredenciais() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, jwtEncoder, Duration.ofHours(1));

        Administrador administrador = new Administrador();
        administrador.setSenha("$2a$10$hash");
        when(repository.findByEmailIgnoreCase("admin@jurisfacil.com")).thenReturn(Optional.of(administrador));
        when(passwordEncoder.matches("senha-incorreta", administrador.getSenha())).thenReturn(false);

        assertThrows(
            CredenciaisInvalidasException.class,
            () -> authService.login(new LoginRequest("admin@jurisfacil.com", "senha-incorreta"))
        );
    }

    @Test
    void loginComEmailDesconhecidoRejeitaCredenciais() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, jwtEncoder, Duration.ofHours(1));

        when(repository.findByEmailIgnoreCase("inexistente@jurisfacil.com")).thenReturn(Optional.empty());

        assertThrows(
            CredenciaisInvalidasException.class,
            () -> authService.login(new LoginRequest("inexistente@jurisfacil.com", "senha"))
        );
    }

    @Test
    void senhaProvisoriaEmiteTokenRestrito() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, jwtEncoder, Duration.ofHours(1));

        Administrador administrador = new Administrador();
        administrador.setId(5L);
        administrador.setNome("Nova");
        administrador.setEmail("nova@jurisfacil.com");
        administrador.setSenha("$2a$10$hash");
        administrador.setTrocarSenha(true);
        when(repository.findByEmailIgnoreCase("nova@jurisfacil.com")).thenReturn(Optional.of(administrador));
        when(passwordEncoder.matches("provisoria-12345", "$2a$10$hash")).thenReturn(true);
        org.mockito.ArgumentCaptor<org.springframework.security.oauth2.jwt.JwtEncoderParameters> captor =
            org.mockito.ArgumentCaptor.forClass(org.springframework.security.oauth2.jwt.JwtEncoderParameters.class);
        when(jwtEncoder.encode(captor.capture())).thenReturn(
            Jwt.withTokenValue("token").header("alg", "HS256").claim("sub", "5").build());

        var resposta = authService.login(new LoginRequest("nova@jurisfacil.com", "provisoria-12345"));

        assertEquals(true, resposta.trocarSenha());
        assertEquals(java.util.List.of("SENHA_PROVISORIA"), captor.getValue().getClaims().getClaim("roles"));
    }

    @Test
    void trocarSenhaExigeSenhaAtualCorreta() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, mock(JwtEncoder.class), Duration.ofHours(1));
        Administrador administrador = new Administrador();
        administrador.setId(5L);
        administrador.setSenha("$2a$10$hash");
        when(repository.findById(5L)).thenReturn(Optional.of(administrador));
        when(passwordEncoder.matches("errada", "$2a$10$hash")).thenReturn(false);

        assertThrows(backend.exception.RequisicaoInvalidaException.class, () -> authService.trocarSenha(
            5L, new backend.dto.TrocaSenhaRequest("errada", "uma-senha-nova-longa")));
    }

    @Test
    void trocarSenhaLiberaAcessoCompletoEMarcaHorario() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        JwtEncoder jwtEncoder = mock(JwtEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, jwtEncoder, Duration.ofHours(1));
        Administrador administrador = new Administrador();
        administrador.setId(5L);
        administrador.setNome("Nova");
        administrador.setEmail("nova@jurisfacil.com");
        administrador.setSenha("$2a$10$hash");
        administrador.setTrocarSenha(true);
        when(repository.findById(5L)).thenReturn(Optional.of(administrador));
        when(passwordEncoder.matches("provisoria-12345", "$2a$10$hash")).thenReturn(true);
        when(passwordEncoder.matches("uma-senha-nova-longa", "$2a$10$hash")).thenReturn(false);
        when(passwordEncoder.encode("uma-senha-nova-longa")).thenReturn("$2a$10$novo");
        when(jwtEncoder.encode(any())).thenReturn(
            Jwt.withTokenValue("token-novo").header("alg", "HS256").claim("sub", "5").build());

        var resposta = authService.trocarSenha(5L,
            new backend.dto.TrocaSenhaRequest("provisoria-12345", "uma-senha-nova-longa"));

        assertEquals("token-novo", resposta.token());
        assertEquals(false, resposta.trocarSenha());
        assertEquals(false, administrador.isTrocarSenha());
        assertEquals("$2a$10$novo", administrador.getSenha());
        org.junit.jupiter.api.Assertions.assertNotNull(administrador.getSenhaAlteradaEm());
    }

    @Test
    void senhaAtualAcimaDe72BytesRespondeComoIncorreta() {
        AdministradorRepository repository = mock(AdministradorRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        AuthService authService = new AuthService(repository, passwordEncoder, mock(JwtEncoder.class), Duration.ofHours(1));
        Administrador administrador = new Administrador();
        administrador.setId(5L);
        administrador.setSenha("$2a$10$hash");
        when(repository.findById(5L)).thenReturn(Optional.of(administrador));
        when(passwordEncoder.matches(any(), any())).thenThrow(new IllegalArgumentException("password cannot be more than 72 bytes"));

        var ex = assertThrows(backend.exception.RequisicaoInvalidaException.class, () -> authService.trocarSenha(
            5L, new backend.dto.TrocaSenhaRequest("ç".repeat(40), "uma-senha-nova-longa")));
        assertEquals("A senha atual está incorreta.", ex.getMessage());
    }
}
