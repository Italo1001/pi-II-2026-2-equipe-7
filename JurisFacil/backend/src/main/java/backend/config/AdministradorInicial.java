package backend.config;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import backend.model.Administrador;
import backend.repository.AdministradorRepository;

/**
 * Cria o primeiro administrador a partir de ADMIN_EMAIL, ADMIN_NOME e ADMIN_PASSWORD.
 * Não faz nada se as variáveis estiverem vazias ou se o e-mail já existir,
 * então nunca altera a senha de uma conta existente.
 */
@Component
@Order(1)
public class AdministradorInicial implements ApplicationRunner {

    static final int TAMANHO_MINIMO_SENHA = 12;
    private static final Logger logger = LoggerFactory.getLogger(AdministradorInicial.class);

    private final AdministradorRepository administradorRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String nome;
    private final String senha;

    public AdministradorInicial(
            AdministradorRepository administradorRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.email:}") String email,
            @Value("${app.admin.nome:Administrador}") String nome,
            @Value("${app.admin.password:}") String senha) {
        this.administradorRepository = administradorRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        this.nome = nome == null || nome.isBlank() ? "Administrador" : nome.trim();
        this.senha = senha == null ? "" : senha;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isEmpty() && senha.isEmpty()) return;
        if (email.isEmpty() || senha.isEmpty()) {
            logger.warn("Cadastro inicial ignorado: preencha ADMIN_EMAIL e ADMIN_PASSWORD juntos.");
            return;
        }
        // O BCrypt aceita no máximo 72 bytes; letras acentuadas ocupam 2 bytes em UTF-8.
        if (senha.length() < TAMANHO_MINIMO_SENHA || senha.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException(
                "ADMIN_PASSWORD deve ter no mínimo " + TAMANHO_MINIMO_SENHA + " caracteres e no máximo 72 bytes.");
        }
        if (administradorRepository.findByEmailIgnoreCase(email).isPresent()) {
            return;
        }

        Administrador administrador = new Administrador();
        administrador.setNome(nome);
        administrador.setEmail(email);
        administrador.setSenha(passwordEncoder.encode(senha));
        // Só vira master se ainda não houver um: nunca existem dois masters.
        administrador.setMaster(!administradorRepository.existsByMasterTrue());
        administradorRepository.save(administrador);
        logger.info("Administrador inicial criado para {}.", email);
    }
}
