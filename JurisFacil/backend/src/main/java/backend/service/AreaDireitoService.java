package backend.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import backend.config.CacheConfig;
import backend.dto.AreaRequest;
import backend.dto.AreaDireitoComTermosDTO;
import backend.exception.RecursoEmUsoException;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.Termo;
import backend.model.AreaDireito;
import backend.repository.AreaDireitoRepository;
import backend.repository.TermoRepository;

@Service
public class AreaDireitoService {

    private final AreaDireitoRepository areaDireitoRepository;
    private final TermoRepository termoRepository;
    private final ArmazenamentoImagemService armazenamento;

    public AreaDireitoService(
            AreaDireitoRepository areaDireitoRepository,
            TermoRepository termoRepository,
            ArmazenamentoImagemService armazenamento) {
        this.areaDireitoRepository = areaDireitoRepository;
        this.termoRepository = termoRepository;
        this.armazenamento = armazenamento;
    }

    @Cacheable(CacheConfig.AREAS)
    public List<AreaDireito> listarAreas() {
        return areaDireitoRepository.findAll();
    }

    public AreaDireitoComTermosDTO listarTermosPorArea(Long id)
            throws RecursoNaoEncontradoException {
        AreaDireito area = areaDireitoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Área do Direito não encontrada com id " + id));
        List<Termo> termos = termoRepository.findByAtivoTrueAndArea_Id(id);

        return new AreaDireitoComTermosDTO(area.getId(), area.getNome(), termos);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public AreaDireito criar(AreaRequest request) {
        AreaDireito novo = new AreaDireito();
        novo.setNome(request.nome().trim());
        novo.setDescricao(textoOpcional(request.descricao()));
        // Nome repetido viola o UNIQUE do banco e responde 409.
        return areaDireitoRepository.saveAndFlush(novo);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public AreaDireito renomear(Long id, AreaRequest request) throws RecursoNaoEncontradoException {
        AreaDireito existente = buscarArea(id);
        existente.setNome(request.nome().trim());
        existente.setDescricao(textoOpcional(request.descricao()));
        return areaDireitoRepository.saveAndFlush(existente);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public void excluir(Long id) throws RecursoNaoEncontradoException {
        AreaDireito existente = buscarArea(id);
        // Termos inativos também contam: excluir apagaria a referência deles.
        if (termoRepository.existsByArea_Id(id)) {
            throw new RecursoEmUsoException("Área possui termos vinculados.");
        }
        areaDireitoRepository.delete(existente);
    }

    // Sem @Transactional: o envio ao Storage acontece sem segurar uma conexão do banco.
    // Envia primeiro: se o Storage falhar, a imagem atual continua.
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public AreaDireito trocarImagem(Long id, MultipartFile arquivo) throws RecursoNaoEncontradoException {
        AreaDireito existente = buscarArea(id);
        existente.setImagemUrl(armazenamento.enviar(arquivo, "areas"));
        return areaDireitoRepository.save(existente);
    }

    private static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private AreaDireito buscarArea(Long id) throws RecursoNaoEncontradoException {
        return areaDireitoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Área do Direito não encontrada com id " + id));
    }
}
