package backend.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.dto.AdministradorResponse;
import backend.dto.LoginRequest;
import backend.dto.LoginResponse;
import backend.dto.TrocaSenhaRequest;
import backend.exception.RequisicaoInvalidaException;
import backend.exception.CredenciaisInvalidasException;
import backend.model.Administrador;
import backend.repository.AdministradorRepository;

@Service
public class AuthService {

    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final Duration jwtExpiration;
    // Usado quando o e-mail não existe, para que a resposta leve o mesmo tempo
    // e não revele quais e-mails pertencem a administradores.
    private final String hashFicticio;

    public AuthService(
            AdministradorRepository administradorRepository,
            PasswordEncoder passwordEncoder,
            JwtEncoder jwtEncoder,
            @Value("${app.jwt.expiration:PT1H}") Duration jwtExpiration) {
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        if (jwtExpiration.isZero() || jwtExpiration.isNegative()) {
            throw new IllegalArgumentException("A validade do JWT deve ser positiva.");
        }
        this.jwtExpiration = jwtExpiration;
        this.hashFicticio = passwordEncoder.encode("senha-ficticia-para-equalizar-o-tempo");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        Optional<Administrador> encontrado = administradorRepository.findByEmailIgnoreCase(email);
        String hash = encontrado.map(Administrador::getSenha).orElse(hashFicticio);
        boolean senhaConfere = senhaConfere(request.senha(), hash);
        if (encontrado.isEmpty() || !senhaConfere) {
            throw new CredenciaisInvalidasException();
        }
        return emitirLogin(encontrado.get());
    }

    /** Troca a própria senha (também a provisória) e devolve um token com acesso completo. */
    @Transactional
    public LoginResponse trocarSenha(Long idAdministrador, TrocaSenhaRequest request) {
        Administrador administrador = administradorRepository.findById(idAdministrador)
            .orElseThrow(CredenciaisInvalidasException::new);
        if (!senhaConfere(request.senhaAtual(), administrador.getSenha())) {
            throw new RequisicaoInvalidaException("A senha atual está incorreta.");
        }
        PoliticaSenha.validar(request.novaSenha());
        if (passwordEncoder.matches(request.novaSenha(), administrador.getSenha())) {
            throw new RequisicaoInvalidaException("A nova senha deve ser diferente da atual.");
        }
        administrador.setSenha(passwordEncoder.encode(request.novaSenha()));
        administrador.setTrocarSenha(false);
        // Encerra as outras sessões: tokens com a revisão anterior deixam de valer.
        administrador.setSenhaAlteradaEm(Instant.now().truncatedTo(ChronoUnit.MICROS));
        administradorRepository.save(administrador);
        return emitirLogin(administrador);
    }

    /** Senhas acima de 72 bytes nunca conferem (o BCrypt as recusaria com exceção, virando erro 500). */
    private boolean senhaConfere(String senha, String hash) {
        if (senha == null || senha.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > PoliticaSenha.BYTES_MAXIMOS) {
            return false;
        }
        try {
            return passwordEncoder.matches(senha, hash);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private LoginResponse emitirLogin(Administrador administrador) {
        // Com senha provisória, o token só permite trocar a senha (PUT /auth/senha).
        String papel = administrador.isTrocarSenha() ? "SENHA_PROVISORIA" : "ADMIN";
        Instant agora = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        var builder = JwtClaimsSet.builder()
            .issuer("jurisfacil")
            .issuedAt(agora)
            .expiresAt(agora.plus(jwtExpiration))
            .subject(administrador.getId().toString())
            .claim("roles", List.of(papel));
        if (administrador.getSenhaAlteradaEm() != null) {
            builder.claim("credencial", administrador.getSenhaAlteradaEm().toString());
        }
        JwtClaimsSet claims = builder.build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(),
            claims
        )).getTokenValue();

        return new LoginResponse(token, new AdministradorResponse(
            administrador.getId(),
            administrador.getNome(),
            administrador.getEmail(),
            administrador.isMaster()
        ), administrador.isTrocarSenha());
    }
}
