package backend.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import backend.config.CacheConfig;
import backend.model.ConfiguracaoSite;
import backend.repository.ConfiguracaoSiteRepository;

@Service
public class SiteService {

    private final ConfiguracaoSiteRepository configuracaoRepository;
    private final ArmazenamentoImagemService armazenamento;

    public SiteService(ConfiguracaoSiteRepository configuracaoRepository, ArmazenamentoImagemService armazenamento) {
        this.configuracaoRepository = configuracaoRepository;
        this.armazenamento = armazenamento;
    }

    @Cacheable(CacheConfig.SITE)
    @Transactional(readOnly = true)
    public String heroImagemUrl() {
        return configuracaoRepository.findById(ConfiguracaoSite.HERO_IMAGEM_URL)
            .map(ConfiguracaoSite::getValor)
            .orElse(null);
    }

    // Sem @Transactional: o envio ao Storage acontece sem segurar uma conexão do banco.
    // Envia primeiro: se o Storage falhar, a imagem atual continua.
    @CacheEvict(cacheNames = {CacheConfig.TERMOS, CacheConfig.AREAS, CacheConfig.CATEGORIAS, CacheConfig.SITE}, allEntries = true)
    public String trocarHero(MultipartFile arquivo) {
        String url = armazenamento.enviar(arquivo, "hero");
        ConfiguracaoSite config = configuracaoRepository.findById(ConfiguracaoSite.HERO_IMAGEM_URL)
            .orElseGet(() -> new ConfiguracaoSite(ConfiguracaoSite.HERO_IMAGEM_URL, null));
        config.setValor(url);
        configuracaoRepository.save(config);
        return url;
    }
}
