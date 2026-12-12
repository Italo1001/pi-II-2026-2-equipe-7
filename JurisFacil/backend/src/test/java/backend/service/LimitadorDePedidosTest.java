package backend.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

import backend.exception.PedidosDemaisException;

class LimitadorDePedidosTest {

    private static class Relogio extends Clock {
        Instant agora = Instant.parse("2026-12-10T12:00:00Z");
        @Override public ZoneOffset getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return agora; }
    }

    @Test
    void umIpInsistenteNaoEsgotaACotaDosOutrosVisitantes() {
        LimitadorDePedidos limitador = new LimitadorDePedidos(new Relogio());
        for (int i = 0; i < LimitadorDePedidos.MAX_POR_IP; i++) {
            limitador.reservar("10.0.0.1");
        }
        for (int i = 0; i < 100; i++) {
            assertThrows(PedidosDemaisException.class, () -> limitador.reservar("10.0.0.1"));
        }
        assertDoesNotThrow(() -> limitador.reservar("10.0.0.2"));
    }

    @Test
    void cotaGeralCheiaNaoGuardaNovosIps() {
        LimitadorDePedidos limitador = new LimitadorDePedidos(new Relogio());
        for (int i = 0; i < LimitadorDePedidos.MAX_GERAL; i++) {
            limitador.reservar("10.1." + (i / 250) + "." + (i % 250));
        }
        int chaves = limitador.chavesGuardadas();
        for (int i = 0; i < 1000; i++) {
            String ip = "10.9." + (i / 250) + "." + (i % 250);
            assertThrows(PedidosDemaisException.class, () -> limitador.reservar(ip));
        }
        assertEquals(chaves, limitador.chavesGuardadas());
    }

    @Test
    void enderecosIpv6DaMesmaRedeContamJuntos() {
        LimitadorDePedidos limitador = new LimitadorDePedidos(new Relogio());
        for (int i = 1; i <= LimitadorDePedidos.MAX_POR_IP; i++) {
            limitador.reservar("2001:db8:1:2::" + Integer.toHexString(i));
        }
        assertThrows(PedidosDemaisException.class, () -> limitador.reservar("2001:db8:1:2:ffff::9"));
        assertDoesNotThrow(() -> limitador.reservar("2001:db8:1:3::1"));
    }

    @Test
    void avisosPorEmailTemLimiteProprioPorHoraEPorDia() {
        Relogio relogio = new Relogio();
        LimitadorDePedidos limitador = new LimitadorDePedidos(relogio);
        int enviados = 0;
        for (int hora = 0; hora < 23; hora++) {
            for (int i = 0; i < 30; i++) {
                if (limitador.podeAvisarPorEmail()) enviados++;
            }
            if (hora == 0) assertEquals(LimitadorDePedidos.MAX_EMAILS_POR_HORA, enviados);
            relogio.agora = relogio.agora.plus(Duration.ofHours(1));
        }
        assertEquals(LimitadorDePedidos.MAX_EMAILS_POR_DIA, enviados);
        assertFalse(limitador.podeAvisarPorEmail());
        relogio.agora = relogio.agora.plus(Duration.ofHours(1));
        assertTrue(limitador.podeAvisarPorEmail());
    }
}
