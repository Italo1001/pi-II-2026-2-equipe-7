package backend.service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import backend.exception.LoginBloqueadoException;

/**
 * Limita tentativas de login em memória. Cada tentativa é reservada ANTES de conferir a senha,
 * então requisições em paralelo não passam do limite.
 *
 * Contadores (janela de 15 minutos):
 * - por IP: freia quem testa vários e-mails;
 * - por e-mail + IP: freia quem chuta a senha de uma conta;
 * - por e-mail, mais alto: freia ataques distribuídos sem permitir que poucas tentativas
 *   de um estranho bloqueiem o administrador verdadeiro.
 *
 * Suficiente para uma instância do backend; com várias instâncias, cada uma conta as suas.
 */
@Component
public class LoginAttemptLimiter {

    static final int MAX_POR_IP = 20;
    static final int MAX_POR_EMAIL_E_IP = 5;
    static final int MAX_POR_EMAIL = 50;
    static final Duration JANELA = Duration.ofMinutes(15);
    private static final int LIMITE_DE_CHAVES = 10_000;

    private record Tentativas(int quantidade, Instant inicio) {
    }

    private final Map<String, Tentativas> tentativas = new ConcurrentHashMap<>();
    private final Clock clock;

    public LoginAttemptLimiter() {
        this(Clock.systemUTC());
    }

    LoginAttemptLimiter(Clock clock) {
        this.clock = clock;
    }

    /** Conta uma tentativa; lança {@link LoginBloqueadoException} se algum limite foi ultrapassado. */
    public void reservarTentativa(String ip, String email) {
        Instant agora = clock.instant();
        if (tentativas.size() >= LIMITE_DE_CHAVES) {
            tentativas.values().removeIf(registro -> expirou(registro, agora));
        }
        long espera = 0;
        espera = Math.max(espera, incrementar("ip:" + ip, MAX_POR_IP, agora));
        espera = Math.max(espera, incrementar("email-ip:" + email + "|" + ip, MAX_POR_EMAIL_E_IP, agora));
        espera = Math.max(espera, incrementar("email:" + email, MAX_POR_EMAIL, agora));
        if (espera > 0) {
            throw new LoginBloqueadoException(espera);
        }
    }

    /** Login certo: a tentativa não conta contra o IP nem contra a conta. */
    public void registrarSucesso(String ip, String email) {
        tentativas.remove("email-ip:" + email + "|" + ip);
        decrementar("ip:" + ip);
        decrementar("email:" + email);
    }

    /** @return segundos até liberar, ou 0 se ainda está dentro do limite. */
    private long incrementar(String chave, int maximo, Instant agora) {
        Tentativas registro = tentativas.compute(chave, (k, atual) -> atual == null || expirou(atual, agora)
            ? new Tentativas(1, agora)
            : new Tentativas(atual.quantidade() + 1, atual.inicio()));
        if (registro.quantidade() <= maximo) {
            return 0;
        }
        return Math.max(1, Duration.between(agora, registro.inicio().plus(JANELA)).toSeconds());
    }

    private void decrementar(String chave) {
        tentativas.computeIfPresent(chave, (k, atual) -> atual.quantidade() <= 1
            ? null
            : new Tentativas(atual.quantidade() - 1, atual.inicio()));
    }

    private static boolean expirou(Tentativas registro, Instant agora) {
        return !agora.isBefore(registro.inicio().plus(JANELA));
    }
}
