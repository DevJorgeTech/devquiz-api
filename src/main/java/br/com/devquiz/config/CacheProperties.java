package br.com.devquiz.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Configuracao dos caches do projeto, lida de {@code devquiz.cache.caches} no application.yml.
 * O nome de cada cache e a chave do mapa; veja {@link CacheNomes}.
 *
 * <pre>
 * devquiz:
 *   cache:
 *     caches:
 *       modos-jogo:
 *         ttl: 1h
 *         maximum-size: 100
 * </pre>
 */
@Getter
@Setter
@ConfigurationProperties(prefix = "devquiz.cache")
public class CacheProperties {

    private Map<String, Configuracao> caches = new LinkedHashMap<>();

    @Getter
    @Setter
    public static class Configuracao {

        /** Tempo de vida de cada entrada apos a gravacao (ex.: 30m, 1h). Obrigatorio e positivo. */
        private Duration ttl;

        /** Quantidade maxima de entradas. */
        private long maximumSize = 1000;
    }
}
