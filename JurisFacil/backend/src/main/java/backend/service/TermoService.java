package backend.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.config.CacheConfig;
import backend.dto.ExemploRequest;
import backend.dto.ExemploResponse;
import backend.dto.TermoRequest;
import backend.dto.TermoResponse;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.AreaDireito;
import backend.model.Categoria;
import backend.model.Exemplo;
import backend.model.Termo;
import backend.repository.AreaDireitoRepository;
import backend.repository.CategoriaRepository;
import backend.repository.ExemploRepository;
import backend.repository.TermoRepository;

@Service
public class TermoService {

    private static final int TAMANHO_MAXIMO_BUSCA = 150;

    private final TermoRepository termoRepository;
    private final CategoriaRepository categoriaRepository;
    private final AreaDireitoRepository areaDireitoRepository;
    private final ExemploRepository exemploRepository;

    public TermoService(
            TermoRepository termoRepository,
            CategoriaRepository categoriaRepository,
            AreaDireitoRepository areaDireitoRepository,
            ExemploRepository exemploRepository) {
        this.termoRepository = termoRepository;
        this.categoriaRepository = categoriaRepository;
        this.areaDireitoRepository = areaDireitoRepository;
        this.exemploRepository = exemploRepository;
    }

    /** Lista pública: somente termos ativos. */
    @Cacheable(CacheConfig.TERMOS)
    public List<Termo> listarTermos() {
        return termoRepository.findByAtivoTrue();
    }

    /** Detalhe público: um termo inativo responde como não encontrado. */
    public Termo buscarPorId(Long id) throws RecursoNaoEncontradoException {
        return termoRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> naoEncontrado(id));
    }

    /** Exemplos de uso do termo, para a página pública. Termo inativo responde como não encontrado. */
    @Transactional(readOnly = true)
    public List<ExemploResponse> listarExemplosPublicos(Long id) throws RecursoNaoEncontradoException {
        buscarPorId(id);
        return exemplosOrdenados(id);
    }

    @Transactional(readOnly = true)
    public List<ExemploResponse> listarExemplosAdmin(Long id) throws RecursoNaoEncontradoException {
        buscarQualquer(id);
        return exemplosOrdenados(id);
    }

    private List<ExemploResponse> exemplosOrdenados(Long id) {
        return exemploRepository.findByTermo_IdOrderByIdAsc(id).stream()
                .map(e -> new ExemploResponse(e.getId(), id, e.getTexto()))
                .toList();
    }

    /** Painel administrativo: todos os termos, ativos ou não. */
    public List<Termo> listarTodos() {
        return termoRepository.findAll();
    }

    /** Painel administrativo: busca o termo mesmo inativo. */
    public Termo buscarQualquer(Long id) throws RecursoNaoEncontradoException {
        return termoRepository.findById(id)
                .orElseThrow(() -> naoEncontrado(id));
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public TermoResponse alterarAtivo(Long id, boolean ativo) throws RecursoNaoEncontradoException {
        Termo termo = buscarQualquer(id);
        termo.setAtivo(ativo);
        return paraResponse(termoRepository.save(termo));
    }

    public List<Termo> pesquisarTermo(String busca) {
        if (busca == null || busca.trim().isEmpty()) {
            throw new IllegalArgumentException("O parâmetro 'q' não pode estar vazio.");
        }
        if (busca.length() > TAMANHO_MAXIMO_BUSCA) {
            throw new IllegalArgumentException("O parâmetro 'q' é longo demais.");
        }

        return termoRepository.findByAtivoTrueAndNomeContainingIgnoreCase(busca.trim());
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public TermoResponse criar(TermoRequest request) throws RecursoNaoEncontradoException {
        Categoria categoria = buscarCategoria(request.categoriaId());
        AreaDireito area = buscarAreaDireito(request.areaId());

        if (request.exemplos() == null || request.exemplos().stream().noneMatch(e ->
                e != null && e.id() == null && !Boolean.TRUE.equals(e.remover())
                        && e.texto() != null && !e.texto().isBlank())) {
            throw new IllegalArgumentException("Informe pelo menos um exemplo de uso.");
        }
        Termo termo = new Termo();
        preencher(termo, request, categoria, area);
        termo.setAtivo(request.ativo() == null || request.ativo());

        Termo salvo = termoRepository.save(termo);
        aplicarExemplos(salvo, request.exemplos());
        return paraResponse(salvo);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public TermoResponse atualizar(Long id, TermoRequest request) throws RecursoNaoEncontradoException {
        Termo termo = buscarQualquer(id);
        // Sem categoria no pedido, o termo mantém a que já tinha.
        Categoria categoria = request.categoriaId() == null ? termo.getCategoria() : buscarCategoria(request.categoriaId());
        AreaDireito area = buscarAreaDireito(request.areaId());

        preencher(termo, request, categoria, area);
        if (request.ativo() != null) {
            termo.setAtivo(request.ativo());
        }

        Termo salvo = termoRepository.save(termo);
        aplicarExemplos(salvo, request.exemplos());
        return paraResponse(salvo);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public void excluir(Long id) throws RecursoNaoEncontradoException {
        Termo termo = buscarQualquer(id);
        exemploRepository.deleteByTermoId(id);
        termoRepository.delete(termo);
    }

    @Transactional
    public ExemploResponse adicionarExemplo(Long termoId, ExemploRequest request)
            throws RecursoNaoEncontradoException {
        Termo termo = buscarQualquer(termoId);
        Exemplo exemplo = new Exemplo();
        exemplo.setTexto(request.texto().trim());
        exemplo.setTermo(termo);

        Exemplo salvo = exemploRepository.save(exemplo);
        return new ExemploResponse(salvo.getId(), termo.getId(), salvo.getTexto());
    }

    @Transactional
    public ExemploResponse atualizarExemplo(Long termoId, Long exemploId, ExemploRequest request)
            throws RecursoNaoEncontradoException {
        buscarQualquer(termoId);
        Exemplo exemplo = exemploRepository.findByIdAndTermo_Id(exemploId, termoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Exemplo não encontrado para o termo informado"));

        exemplo.setTexto(request.texto().trim());
        Exemplo atualizado = exemploRepository.save(exemplo);
        return new ExemploResponse(atualizado.getId(), termoId, atualizado.getTexto());
    }

    private void aplicarExemplos(Termo termo, List<TermoRequest.AlteracaoExemplo> mudancas) {
        if (mudancas == null) return;
        var ids = new java.util.HashSet<Long>();
        for (var item : mudancas) {
            if (item.id() != null && !ids.add(item.id()))
                throw new IllegalArgumentException("Exemplo repetido.");
            if (Boolean.TRUE.equals(item.remover()) && item.id() == null)
                throw new IllegalArgumentException("Informe o exemplo a remover.");
            if (!Boolean.TRUE.equals(item.remover()) && (item.texto() == null || item.texto().isBlank()))
                throw new IllegalArgumentException("Informe o texto do exemplo.");
            Exemplo exemplo = item.id() == null ? new Exemplo() :
                    exemploRepository.findByIdAndTermo_Id(item.id(), termo.getId())
                        .orElseThrow(() -> new IllegalArgumentException("Exemplo não pertence a este termo."));
            if (Boolean.TRUE.equals(item.remover())) {
                exemploRepository.delete(exemplo);
            } else {
                exemplo.setTermo(termo);
                exemplo.setTexto(item.texto().trim());
                exemploRepository.save(exemplo);
            }
        }
    }

    private static void preencher(Termo termo, TermoRequest request, Categoria categoria, AreaDireito area) {
        termo.setNome(request.termo().trim());
        termo.setSignificado(request.significado().trim());
        termo.setExplicacaoClara(textoOpcional(request.explicacaoClara()));
        termo.setFonte(textoOpcional(request.fonte()));
        termo.setCategoria(categoria);
        termo.setAreaDireito(area);
    }

    /** Campo opcional: vazio ou só espaços vira null. */
    private static String textoOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return valor.trim();
    }

    private static RecursoNaoEncontradoException naoEncontrado(Long id) {
        return new RecursoNaoEncontradoException("Termo não encontrado com id " + id);
    }

    /** Categoria é opcional: sem id, o termo fica sem categoria. */
    private Categoria buscarCategoria(Long id) throws RecursoNaoEncontradoException {
        if (id == null) {
            return null;
        }
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada com id " + id));
    }

    private AreaDireito buscarAreaDireito(Long id) throws RecursoNaoEncontradoException {
        return areaDireitoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Área do Direito não encontrada com id " + id));
    }

    private TermoResponse paraResponse(Termo termo) {
        return new TermoResponse(
                termo.getId(),
                termo.getNome(),
                termo.getSignificado(),
                termo.getExplicacaoClara(),
                termo.getFonte(),
                termo.getCategoriaId(),
                termo.getAreaId(),
                termo.isAtivo());
    }

}
