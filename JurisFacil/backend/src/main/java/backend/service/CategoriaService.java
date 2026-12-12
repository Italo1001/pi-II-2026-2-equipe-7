package backend.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import backend.config.CacheConfig;
import backend.dto.NomeRequest;
import backend.dto.CategoriaComTermosDTO;
import backend.exception.RecursoEmUsoException;
import backend.exception.RecursoNaoEncontradoException;
import backend.model.Categoria;
import backend.model.Termo;
import backend.repository.CategoriaRepository;
import backend.repository.TermoRepository;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final TermoRepository termoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, TermoRepository termoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.termoRepository = termoRepository;
    }

    @Cacheable(CacheConfig.CATEGORIAS)
    public List<Categoria> listarCategorias() {
        return categoriaRepository.findAll();
    }

    public CategoriaComTermosDTO listarTermosPorCategoriaComDTO(Long id) throws RecursoNaoEncontradoException {
        Categoria categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Categoria não encontrada com id " + id));

        List<Termo> termos = termoRepository.findByAtivoTrueAndCategoriaId(id);
        return new CategoriaComTermosDTO(categoria.getId(), categoria.getNome(), termos);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public Categoria criar(NomeRequest request) {
        Categoria novo = new Categoria();
        novo.setNome(request.nome().trim());
        // Nome repetido viola o UNIQUE do banco e responde 409.
        return categoriaRepository.saveAndFlush(novo);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public Categoria renomear(Long id, NomeRequest request) throws RecursoNaoEncontradoException {
        Categoria existente = buscarCategoria(id);
        existente.setNome(request.nome().trim());
        return categoriaRepository.saveAndFlush(existente);
    }

    @Transactional
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public void excluir(Long id) throws RecursoNaoEncontradoException {
        Categoria existente = buscarCategoria(id);
        // Termos inativos também contam: excluir apagaria a referência deles.
        if (termoRepository.existsByCategoriaId(id)) {
            throw new RecursoEmUsoException("Categoria possui termos vinculados.");
        }
        categoriaRepository.delete(existente);
    }

    private Categoria buscarCategoria(Long id) throws RecursoNaoEncontradoException {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Categoria não encontrada com id " + id));
    }
}
