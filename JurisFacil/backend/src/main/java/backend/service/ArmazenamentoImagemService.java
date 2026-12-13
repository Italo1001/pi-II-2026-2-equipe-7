package backend.service;

import java.io.IOException;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

import backend.exception.ArmazenamentoIndisponivelException;
import backend.exception.ImagemInvalidaException;

/**
 * Envia imagens ao Supabase Storage pela API REST, usando a chave service role, que fica só no servidor.
 * O bucket é público para leitura; a gravação só acontece por aqui, depois de validar o arquivo.
 */
@Service
public class ArmazenamentoImagemService {

    static final long TAMANHO_MAXIMO = 5L * 1024 * 1024;
    private static final Duration TEMPO_CONEXAO = Duration.ofSeconds(5);
    private static final Duration TEMPO_RESPOSTA = Duration.ofSeconds(30);
    private static final Map<String, String> EXTENSOES = Map.of(
        "image/jpeg", "jpg",
        "image/png", "png",
        "image/webp", "webp"
    );
    private static final Logger logger = LoggerFactory.getLogger(ArmazenamentoImagemService.class);

    private final String supabaseUrl;
    private final String chave;
    private final String bucket;
    private final RestClient restClient;

    @Autowired
    public ArmazenamentoImagemService(
            @Value("${app.supabase.url:}") String supabaseUrl,
            @Value("${app.supabase.service-role-key:}") String chave,
            @Value("${app.supabase.bucket:jurisfacil-imagens}") String bucket) {
        this(supabaseUrl, chave, bucket, RestClient.builder().requestFactory(fabricaComTempoLimite()));
    }

    ArmazenamentoImagemService(String supabaseUrl, String chave, String bucket, RestClient.Builder builder) {
        this.supabaseUrl = supabaseUrl == null ? "" : supabaseUrl.trim().replaceAll("/+$", "");
        this.chave = chave == null ? "" : chave.trim();
        this.bucket = bucket;
        this.restClient = builder.build();
    }

    /** Sem limite de tempo, uma falha do Storage deixaria o painel em "Enviando…" para sempre. */
    private static JdkClientHttpRequestFactory fabricaComTempoLimite() {
        HttpClient cliente = HttpClient.newBuilder().connectTimeout(TEMPO_CONEXAO).build();
        JdkClientHttpRequestFactory fabrica = new JdkClientHttpRequestFactory(cliente);
        fabrica.setReadTimeout(TEMPO_RESPOSTA);
        return fabrica;
    }

    /** Valida e envia a imagem; devolve a URL pública. {@code pasta} é fixa no código (hero, areas). */
    public String enviar(MultipartFile arquivo, String pasta) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new ImagemInvalidaException("Selecione uma imagem para enviar.");
        }
        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new ImagemInvalidaException("A imagem deve ter no máximo 5 MB.");
        }
        byte[] bytes;
        try {
            bytes = arquivo.getBytes();
        } catch (IOException ex) {
            throw new ImagemInvalidaException("Não foi possível ler o arquivo enviado.");
        }
        // O tipo vem do conteúdo, não do nome nem do cabeçalho enviado pelo navegador.
        String tipo = detectarTipo(bytes);
        if (tipo == null) {
            throw new ImagemInvalidaException("Envie uma imagem JPEG, PNG ou WebP.");
        }
        if (supabaseUrl.isEmpty() || chave.isEmpty()) {
            throw new ArmazenamentoIndisponivelException(
                HttpStatus.SERVICE_UNAVAILABLE, "Envio de imagens não configurado.", null);
        }

        String nome = pasta + "/" + UUID.randomUUID() + "." + EXTENSOES.get(tipo);
        try {
            restClient.post()
                .uri(supabaseUrl + "/storage/v1/object/" + bucket + "/" + nome)
                .header("Authorization", "Bearer " + chave)
                .header("apikey", chave)
                .contentType(MediaType.parseMediaType(tipo))
                .body(bytes)
                .retrieve()
                .toBodilessEntity();
        } catch (RestClientException ex) {
            logger.error("Falha ao enviar imagem ao Supabase Storage", ex);
            throw new ArmazenamentoIndisponivelException(
                HttpStatus.BAD_GATEWAY, "Não foi possível salvar a imagem agora. Tente novamente.", ex);
        }
        return supabaseUrl + "/storage/v1/object/public/" + bucket + "/" + nome;
    }

    static String detectarTipo(byte[] b) {
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G'
                && b[4] == 0x0D && b[5] == 0x0A && b[6] == 0x1A && b[7] == 0x0A) {
            return "image/png";
        }
        if (b.length >= 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P') {
            return "image/webp";
        }
        return null;
    }
}
