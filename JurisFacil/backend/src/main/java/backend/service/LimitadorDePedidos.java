package backend.service;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import backend.exception.PedidosDemaisException;

/**
 * Limites em memória para os pedidos de novos termos (zeram quando o servidor reinicia):
 * - por IP (IPv6 conta pela rede /64, que costuma ser de uma só pessoa): 5 por hora;
 * - geral: 60 por hora. Só pedidos que passaram no limite do IP contam aqui, então um IP
 *   insistente não bloqueia os outros visitantes. Com a cota geral cheia, nenhum IP novo é guardado,
 *   o que mantém a memória pequena;
 * - e-mails de aviso: 10 por hora e 40 por dia, abaixo da cota grátis do Resend.
 *   Passando disso, o pedido fica só no painel.
 */
@Component
public class LimitadorDePedidos {

    static final int MAX_POR_IP = 5;
    static final int MAX_GERAL = 60;
    static final int MAX_EMAILS_POR_HORA = 10;
    static final int MAX_EMAILS_POR_DIA = 40;
    private static final Duration HORA = Duration.ofHours(1);
    private static final Duration DIA = Duration.ofDays(1);

    private record Contagem(int quantidade, Instant inicio) {
    }

    private final Map<String, Contagem> contagens = new HashMap<>();
    private final Clock clock;
    private final int maxEmailsPorHora;
    private final int maxEmailsPorDia;

    @Autowired
    public LimitadorDePedidos(
            @Value("${app.pedidos.max-emails-por-hora:" + MAX_EMAILS_POR_HORA + "}") int maxEmailsPorHora,
            @Value("${app.pedidos.max-emails-por-dia:" + MAX_EMAILS_POR_DIA + "}") int maxEmailsPorDia) {
        this(Clock.systemUTC(), maxEmailsPorHora, maxEmailsPorDia);
    }

    LimitadorDePedidos(Clock clock) {
        this(clock, MAX_EMAILS_POR_HORA, MAX_EMAILS_POR_DIA);
    }

    LimitadorDePedidos(Clock clock, int maxEmailsPorHora, int maxEmailsPorDia) {
        this.clock = clock;
        this.maxEmailsPorHora = maxEmailsPorHora;
        this.maxEmailsPorDia = maxEmailsPorDia;
    }

    /** Conta um pedido; lança {@link PedidosDemaisException} se passou do limite. */
    public synchronized void reservar(String ip) {
        Instant agora = clock.instant();
        limparExpirados(agora);
        if (atual("geral", HORA, agora) >= MAX_GERAL) {
            throw new PedidosDemaisException();
        }
        String chave = "ip:" + chaveDoIp(ip);
        if (atual(chave, HORA, agora) >= MAX_POR_IP) {
            throw new PedidosDemaisException();
        }
        somar(chave, HORA, agora);
        somar("geral", HORA, agora);
    }

    /** true (e conta) se ainda cabe um e-mail de aviso na hora e no dia. */
    public synchronized boolean podeAvisarPorEmail() {
        Instant agora = clock.instant();
        if (atual("email-hora", HORA, agora) >= maxEmailsPorHora
                || atual("email-dia", DIA, agora) >= maxEmailsPorDia) {
            return false;
        }
        somar("email-hora", HORA, agora);
        somar("email-dia", DIA, agora);
        return true;
    }

    synchronized int chavesGuardadas() {
        return contagens.size();
    }

    private int atual(String chave, Duration janela, Instant agora) {
        Contagem c = contagens.get(chave);
        return c == null || expirou(c, janela, agora) ? 0 : c.quantidade();
    }

    private void somar(String chave, Duration janela, Instant agora) {
        contagens.compute(chave, (k, c) -> c == null || expirou(c, janela, agora)
            ? new Contagem(1, agora)
            : new Contagem(c.quantidade() + 1, c.inicio()));
    }

    /** As chaves de IP valem uma hora; as de e-mail por dia ficam (são poucas). */
    private void limparExpirados(Instant agora) {
        contagens.entrySet().removeIf(e -> e.getKey().startsWith("ip:") && expirou(e.getValue(), HORA, agora));
    }

    private static boolean expirou(Contagem c, Duration janela, Instant agora) {
        return !agora.isBefore(c.inicio().plus(janela));
    }

    /** IPv6: só os primeiros 64 bits (a rede da pessoa). Só endereço literal: nunca consulta DNS. */
    static String chaveDoIp(String ip) {
        String semZona = ip == null ? "" : ip.replaceAll("%.*$", "");
        if (!semZona.contains(":") || !semZona.matches("[0-9A-Fa-f:.]+")) {
            return String.valueOf(ip);
        }
        try {
            InetAddress endereco = InetAddress.getByName(semZona);
            if (endereco instanceof Inet6Address) {
                return HexFormat.of().formatHex(endereco.getAddress(), 0, 8) + "::/64";
            }
            return endereco.getHostAddress();
        } catch (UnknownHostException ex) {
            return ip;
        }
    }
}
