package backend.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.dto.SolicitacaoRequest;
import backend.dto.SolicitacaoResponse;
import backend.exception.RecursoEmUsoException;
import backend.exception.RecursoNaoEncontradoException;
import backend.exception.RequisicaoInvalidaException;
import backend.model.SolicitacaoTermo;
import backend.model.StatusSolicitacao;
import backend.repository.SolicitacaoTermoRepository;
import backend.repository.TermoRepository;

/** Pedidos de novos termos feitos pelos visitantes. */
@Service
public class SolicitacaoService {

    private final SolicitacaoTermoRepository repository;
    private final TermoRepository termoRepository;
    private final LimitadorDePedidos limitador;
    private final NotificacaoService notificacaoService;
    private final NotificadorEmail notificador;

    public SolicitacaoService(SolicitacaoTermoRepository repository, TermoRepository termoRepository,
            LimitadorDePedidos limitador, NotificacaoService notificacaoService, NotificadorEmail notificador) {
        this.repository = repository;
        this.termoRepository = termoRepository;
        this.limitador = limitador;
        this.notificacaoService = notificacaoService;
        this.notificador = notificador;
    }

    /**
     * Registra o pedido. O mesmo termo ainda pendente só soma na contagem (sem novo e-mail),
     * para que pedidos repetidos não lotem a caixa do supervisor.
     */
    @Transactional
    public void registrar(SolicitacaoRequest request, String ip) {
        if (request.website() != null && !request.website().isBlank()) {
            return; // campo escondido preenchido: robô. Responde como sucesso e não guarda nada.
        }
        // Remove caracteres invisíveis (largura zero, inversão de direção, NUL) e junta os espaços.
        String termo = request.termo().replaceAll("\\p{Cf}", "").replaceAll("[\\p{Cc}\\s]+", " ").strip();
        if (termo.isEmpty()) {
            throw new RequisicaoInvalidaException("Informe o termo.");
        }
        String comentario = request.comentario() == null ? null
            : request.comentario().replaceAll("\\p{Cf}", "").replaceAll("\\r\\n?", "\n")
                .replaceAll("[\\p{Cc}&&[^\\n]]", "").strip();
        if (comentario != null && comentario.isEmpty()) {
            comentario = null;
        }
        limitador.reservar(ip);
        if (termoRepository.existsByAtivoTrueAndNomeIgnoreCase(termo)) {
            throw new RecursoEmUsoException("Esse termo já está no dicionário.");
        }
        var pendente = repository.findFirstByStatusAndTermoIgnoreCase(StatusSolicitacao.PENDENTE, termo);
        if (pendente.isPresent()) {
            pendente.get().contarNovoPedido();
            return;
        }
        repository.save(new SolicitacaoTermo(termo, comentario));
        String destino = notificacaoService.destino();
        // Limite próprio de e-mails: uma enxurrada de pedidos não esgota a cota do Resend.
        if (destino != null && limitador.podeAvisarPorEmail()) {
            notificador.avisarNovoPedido(destino, termo, comentario);
        }
    }

    /** Pendentes primeiro; dentro de cada grupo, os mais recentes primeiro. */
    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> listar() {
        // Todos os pendentes (nunca somem da lista) e os 100 resolvidos mais recentes.
        return java.util.stream.Stream.concat(
                repository.findByStatusOrderByCriadoEmDesc(StatusSolicitacao.PENDENTE).stream(),
                repository.findTop100ByStatusNotOrderByAtualizadoEmDesc(StatusSolicitacao.PENDENTE).stream())
            .map(SolicitacaoResponse::de)
            .toList();
    }

    @Transactional
    public SolicitacaoResponse alterarStatus(Long id, StatusSolicitacao status) throws RecursoNaoEncontradoException {
        SolicitacaoTermo solicitacao = repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
        solicitacao.setStatus(status);
        return SolicitacaoResponse.de(repository.saveAndFlush(solicitacao));
    }

    /** Apaga um pedido já resolvido. Pendentes não podem ser apagados: primeiro são adicionados ou descartados. */
    @Transactional
    public void apagar(Long id) throws RecursoNaoEncontradoException {
        SolicitacaoTermo solicitacao = repository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado."));
        if (solicitacao.getStatus() == StatusSolicitacao.PENDENTE) {
            throw new RecursoEmUsoException("Só pedidos adicionados ou descartados podem ser apagados.");
        }
        repository.delete(solicitacao);
    }
}
