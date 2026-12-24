package br.com.devquiz.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Caches locais (Caffeine). Os caches existem SOMENTE se declarados no application.yml, cada um
 * com o seu ttl: usar {@code @Cacheable} com um nome nao declarado falha, em vez de criar um cache
 * implicito sem expiracao.
 */
@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager(CacheProperties propriedades) {
        validar(propriedades);

        List<CaffeineCache> caches = propriedades.getCaches().entrySet().stream()
                .map(entrada -> criar(entrada.getKey(), entrada.getValue()))
                .toList();

        SimpleCacheManager gerenciador = new SimpleCacheManager();
        gerenciador.setCaches(caches);
        gerenciador.initializeCaches();
        return gerenciador;
    }

    private CaffeineCache criar(String nome, CacheProperties.Configuracao configuracao) {
        return new CaffeineCache(nome, Caffeine.newBuilder()
                .expireAfterWrite(configuracao.getTtl())
                .maximumSize(configuracao.getMaximumSize())
                .recordStats()
                .build());
    }

    /** Falha na inicializacao se um cache do projeto nao estiver declarado ou tiver configuracao invalida. */
    private void validar(CacheProperties propriedades) {
        List<String> ausentes = CacheNomes.TODOS.stream()
                .filter(nome -> !propriedades.getCaches().containsKey(nome))
                .toList();
        if (!ausentes.isEmpty()) {
            throw new IllegalStateException("Caches sem declaração em devquiz.cache.caches (application.yml): "
                    + ausentes + ". Declare cada cache com o seu ttl.");
        }
        propriedades.getCaches().forEach((nome, configuracao) -> {
            if (configuracao.getTtl() == null || configuracao.getTtl().isZero() || configuracao.getTtl().isNegative()) {
                throw new IllegalStateException("O cache '" + nome + "' deve declarar um ttl positivo em "
                        + "devquiz.cache.caches." + nome + ".ttl (application.yml).");
            }
            if (configuracao.getMaximumSize() <= 0) {
                throw new IllegalStateException("O cache '" + nome + "' deve declarar maximum-size maior que zero.");
            }
        });
    }
}
