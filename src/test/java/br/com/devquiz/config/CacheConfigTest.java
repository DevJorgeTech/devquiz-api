package br.com.devquiz.config;

import com.github.benmanes.caffeine.cache.Cache;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CacheConfigTest {

    private static CacheProperties.Configuracao configuracao(Duration ttl, long maximo) {
        CacheProperties.Configuracao configuracao = new CacheProperties.Configuracao();
        configuracao.setTtl(ttl);
        configuracao.setMaximumSize(maximo);
        return configuracao;
    }

    private static CacheProperties propriedades(Map<String, CacheProperties.Configuracao> caches) {
        CacheProperties propriedades = new CacheProperties();
        Map<String, CacheProperties.Configuracao> completas = new LinkedHashMap<>();
        for (String nome : CacheNomes.TODOS) {
            completas.put(nome, configuracao(Duration.ofHours(1), 100));
        }
        completas.putAll(caches);
        propriedades.setCaches(completas);
        return propriedades;
    }

    private final CacheConfig config = new CacheConfig();

    @Test
    void criaSomenteOsCachesDeclaradosComTtlEMaximo() {
        CacheManager gerenciador = config.cacheManager(propriedades(
                Map.of(CacheNomes.MODOS_JOGO, configuracao(Duration.ofMinutes(90), 25))));

        assertNotNull(gerenciador.getCache(CacheNomes.MODOS_JOGO));
        assertNotNull(gerenciador.getCache(CacheNomes.CATEGORIAS));
        assertNotNull(gerenciador.getCache(CacheNomes.NIVEIS_DIFICULDADE));
        assertNull(gerenciador.getCache("cache-nao-declarado"));

        Cache<Object, Object> nativo = ((CaffeineCache) gerenciador.getCache(CacheNomes.MODOS_JOGO)).getNativeCache();
        assertEquals(90, nativo.policy().expireAfterWrite().orElseThrow().getExpiresAfter(TimeUnit.MINUTES));
        assertEquals(25, nativo.policy().eviction().orElseThrow().getMaximum());
    }

    @Test
    void falhaQuandoUmCacheDoProjetoNaoEstaDeclarado() {
        Map<String, CacheProperties.Configuracao> incompletas = new LinkedHashMap<>();
        incompletas.put(CacheNomes.MODOS_JOGO, configuracao(Duration.ofHours(1), 10));
        incompletas.put(CacheNomes.CATEGORIAS, configuracao(Duration.ofHours(1), 10));
        incompletas.remove(CacheNomes.NIVEIS_DIFICULDADE);
        // Chama a validacao com um mapa realmente incompleto, sem aplicar os defaults do helper.
        CacheProperties propriedades = new CacheProperties();
        propriedades.setCaches(incompletas);
        IllegalStateException erro = assertThrows(IllegalStateException.class,
                () -> config.cacheManager(propriedades));

        assertTrue(erro.getMessage().contains(CacheNomes.NIVEIS_DIFICULDADE));
    }

    @Test
    void falhaQuandoOTtlNaoEDeclarado() {
        assertThrows(IllegalStateException.class, () -> config.cacheManager(propriedades(
                Map.of(CacheNomes.MODOS_JOGO, configuracao(null, 10)))));
    }

    @Test
    void falhaQuandoOTtlNaoEPositivo() {
        assertThrows(IllegalStateException.class, () -> config.cacheManager(propriedades(
                Map.of(CacheNomes.MODOS_JOGO, configuracao(Duration.ZERO, 10)))));
        assertThrows(IllegalStateException.class, () -> config.cacheManager(propriedades(
                Map.of(CacheNomes.MODOS_JOGO, configuracao(Duration.ofMinutes(-1), 10)))));
    }

    @Test
    void falhaQuandoOMaximoNaoEPositivo() {
        assertThrows(IllegalStateException.class, () -> config.cacheManager(propriedades(
                Map.of(CacheNomes.MODOS_JOGO, configuracao(Duration.ofHours(1), 0)))));
    }
}
