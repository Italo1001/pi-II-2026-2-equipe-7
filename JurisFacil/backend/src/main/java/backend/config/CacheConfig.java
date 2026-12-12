package backend.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Listas públicas guardadas em memória: o banco fica em outro continente e cada consulta custa caro.
 * Toda edição pelo painel limpa todas elas (ver {@link #TODAS}). Uma alteração feita direto no banco
 * só aparece depois que o backend reinicia.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String TERMOS = "termosPublicos";
    public static final String AREAS = "areas";
    public static final String CATEGORIAS = "categorias";
    public static final String SITE = "site";

    @Bean
    public CacheManager cacheManager() {
        return new ConcurrentMapCacheManager(TERMOS, AREAS, CATEGORIAS, SITE);
    }
}
