package backend.service;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import backend.exception.ServicoIndisponivelException;

/**
 * Envia e-mails pelo Resend (API HTTPS). O Render grátis bloqueia SMTP, por isso não usamos Gmail direto.
 * A chave fica só no servidor (RESEND_API_KEY). Sem ela, os pedidos continuam no painel, só sem e-mail.
 */
@Component
public class NotificadorEmail {

    private static final String URL_RESEND = "https://api.resend.com/emails";
    private static final Logger logger = LoggerFactory.getLogger(NotificadorEmail.class);

    private final String chave;
    private final String remetente;
    private final String urlSite;
    private final RestClient restClient;
    private final Executor executor;

    @Autowired
    public NotificadorEmail(
            @Value("${app.resend.api-key:}") String chave,
            @Value("${app.resend.from:JurisFácil <onboarding@resend.dev>}") String remetente,
            @Value("${app.site.url:https://jurisfascil.vercel.app}") String urlSite) {
        this(chave, remetente, urlSite, RestClient.builder().requestFactory(fabricaComTempoLimite()), filaDeEnvio());
    }

    NotificadorEmail(String chave, String remetente, String urlSite, RestClient.Builder builder, Executor executor) {
        this.chave = chave == null ? "" : chave.trim();
        this.remetente = remetente;
        this.urlSite = urlSite == null ? "" : urlSite.trim().replaceAll("/+$", "");
        this.restClient = builder.build();
        this.executor = executor;
    }

    private static JdkClientHttpRequestFactory fabricaComTempoLimite() {
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(
            HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        fabrica.setReadTimeout(Duration.ofSeconds(15));
        return fabrica;
    }

    /** Uma linha de envio em segundo plano; se acumular mais de 50 avisos, os excedentes são descartados. */
    private static Executor filaDeEnvio() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(50), tarefa -> {
                Thread t = new Thread(tarefa, "envio-email");
                t.setDaemon(true);
                return t;
            }, (tarefa, fila) -> logger.warn("Fila de e-mails cheia: aviso descartado."));
        return executor;
    }

    public boolean configurado() {
        return !chave.isEmpty();
    }

    /** Em segundo plano: o visitante não espera o e-mail, e uma falha só vai para o log. */
    public void avisarNovoPedido(String destino, String termo, String comentario) {
        if (!configurado()) {
            logger.info("Pedido de novo termo registrado sem e-mail: RESEND_API_KEY não configurada.");
            return;
        }
        String texto = "Um visitante do JurisFácil não encontrou um termo e pediu para adicioná-lo.\n\n"
            + "Termo: " + termo + "\n"
            + (comentario == null ? "" : "Comentário: " + comentario + "\n")
            + "\nVeja e responda os pedidos no painel: " + urlSite + "/admin/previa/pedidos\n";
        executor.execute(() -> {
            try {
                enviar(destino, assunto(termo), texto);
            } catch (RestClientException ex) {
                logger.error("Falha ao enviar o aviso de novo pedido pelo Resend", ex);
            }
        });
    }

    /** Na hora, para o master conferir no painel se os avisos estão chegando. */
    public void enviarTeste(String destino) {
        if (!configurado()) {
            throw new ServicoIndisponivelException(HttpStatus.SERVICE_UNAVAILABLE,
                "O envio de e-mails ainda não foi configurado no servidor (RESEND_API_KEY).", null);
        }
        try {
            enviar(destino, "Teste de aviso do JurisFácil",
                "Tudo certo: os pedidos de novos termos serão avisados neste e-mail.\n\n"
                    + "Painel de pedidos: " + urlSite + "/admin/previa/pedidos\n");
        } catch (HttpClientErrorException ex) {
            logger.warn("Resend recusou o e-mail de teste: {}", ex.getStatusCode());
            throw new ServicoIndisponivelException(HttpStatus.BAD_GATEWAY,
                "O serviço de e-mail recusou o envio para este endereço. Sem um domínio verificado no Resend, "
                    + "ele só entrega no e-mail dono da conta Resend.", ex);
        } catch (RestClientException ex) {
            logger.error("Falha ao enviar o e-mail de teste pelo Resend", ex);
            throw new ServicoIndisponivelException(HttpStatus.BAD_GATEWAY,
                "Não foi possível enviar o e-mail agora. Tente novamente.", ex);
        }
    }

    private void enviar(String destino, String assunto, String texto) {
        restClient.post()
            .uri(URL_RESEND)
            .header("Authorization", "Bearer " + chave)
            .contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("from", remetente, "to", List.of(destino), "subject", assunto, "text", texto))
            .retrieve()
            .toBodilessEntity();
    }

    static String assunto(String termo) {
        String limpo = termo.replaceAll("[\\p{Cntrl}\\s]+", " ").trim();
        return "Pedido de novo termo: " + limpo;
    }
}
