package backend.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import backend.exception.LoginBloqueadoException;

class LoginAttemptLimiterTest {

    private static final Instant INICIO = Instant.parse("2026-01-01T00:00:00Z");
    private static final String EMAIL = "admin@jurisfacil.com";

    @Test
    void bloqueiaQuemChutaASenhaDeUmaConta() {
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(new RelogioAjustavel(INICIO));
        for (int i = 0; i < LoginAttemptLimiter.MAX_POR_EMAIL_E_IP; i++) {
            limiter.reservarTentativa("10.0.0.1", EMAIL);
        }

        assertThrows(LoginBloqueadoException.class, () -> limiter.reservarTentativa("10.0.0.1", EMAIL));
    }

    @Test
    void ataqueDeUmIpNaoBloqueiaOAdministradorEmOutroIp() {
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(new RelogioAjustavel(INICIO));
        for (int i = 0; i <= LoginAttemptLimiter.MAX_POR_EMAIL_E_IP; i++) {
            try {
                limiter.reservarTentativa("203.0.113.9", EMAIL);
            } catch (LoginBloqueadoException esperado) {
                // o atacante foi bloqueado
            }
        }

        assertDoesNotThrow(() -> limiter.reservarTentativa("198.51.100.7", EMAIL));
    }

    @Test
    void bloqueiaOIpQueTentaMuitosEmails() {
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(new RelogioAjustavel(INICIO));
        for (int i = 0; i < LoginAttemptLimiter.MAX_POR_IP; i++) {
            limiter.reservarTentativa("10.0.0.1", "email" + i + "@jurisfacil.com");
        }

        assertThrows(LoginBloqueadoException.class,
            () -> limiter.reservarTentativa("10.0.0.1", "novo@jurisfacil.com"));
    }

    @Test
    void limitaAtaqueDistribuidoContraUmaConta() {
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(new RelogioAjustavel(INICIO));
        for (int i = 0; i < LoginAttemptLimiter.MAX_POR_EMAIL; i++) {
            limiter.reservarTentativa("10.0.1." + i, EMAIL);
        }

        assertThrows(LoginBloqueadoException.class, () -> limiter.reservarTentativa("10.0.2.1", EMAIL));
    }

    @Test
    void liberaDepoisDaJanela() {
        RelogioAjustavel relogio = new RelogioAjustavel(INICIO);
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(relogio);
        for (int i = 0; i < LoginAttemptLimiter.MAX_POR_EMAIL_E_IP; i++) {
            limiter.reservarTentativa("10.0.0.1", EMAIL);
        }
        assertThrows(LoginBloqueadoException.class, () -> limiter.reservarTentativa("10.0.0.1", EMAIL));

        relogio.agora = INICIO.plus(LoginAttemptLimiter.JANELA);

        assertDoesNotThrow(() -> limiter.reservarTentativa("10.0.0.1", EMAIL));
    }

    @Test
    void sucessoNaoContaComoTentativa() {
        LoginAttemptLimiter limiter = new LoginAttemptLimiter(new RelogioAjustavel(INICIO));
        for (int i = 0; i < LoginAttemptLimiter.MAX_POR_EMAIL_E_IP * 3; i++) {
            limiter.reservarTentativa("10.0.0.1", EMAIL);
            limiter.registrarSucesso("10.0.0.1", EMAIL);
        }

        assertDoesNotThrow(() -> limiter.reservarTentativa("10.0.0.1", EMAIL));
    }

    private static final class RelogioAjustavel extends Clock {
        private Instant agora;

        RelogioAjustavel(Instant agora) {
            this.agora = agora;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return agora;
        }
    }
}
