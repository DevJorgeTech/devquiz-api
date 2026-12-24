package br.com.devquiz.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.core.io.ClassPathResource;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Regra do projeto: toda chave de cache ({@link CacheNomes#TODOS}) deve estar declarada no
 * application.yml com o seu ttl. Este teste le o arquivo REAL, entao esquecer a declaracao quebra o build.
 */
class CachesDeclaradosNoYmlTest {

    private CacheProperties lerDoApplicationYml() {
        YamlPropertiesFactoryBean leitor = new YamlPropertiesFactoryBean();
        leitor.setResources(new ClassPathResource("application.yml"));
        Properties propriedades = leitor.getObject();
        assertNotNull(propriedades, "application.yml nao encontrado");
        return new Binder(new MapConfigurationPropertySource(propriedades))
                .bind("devquiz.cache", CacheProperties.class)
                .orElseThrow(() -> new AssertionError("devquiz.cache nao declarado no application.yml"));
    }

    @Test
    void todoCacheDoProjetoEstaDeclaradoComTtl() {
        CacheProperties propriedades = lerDoApplicationYml();

        for (String nome : CacheNomes.TODOS) {
            CacheProperties.Configuracao configuracao = propriedades.getCaches().get(nome);
            assertNotNull(configuracao, "Cache sem declaracao no application.yml: " + nome);
            assertNotNull(configuracao.getTtl(), "Cache sem ttl no application.yml: " + nome);
            assertTrue(configuracao.getTtl().isPositive(), "ttl deve ser positivo: " + nome);
        }
    }

    @Test
    void aConfiguracaoDoYmlPassaNaValidacaoDaAplicacao() {
        // sobe o CacheManager com a configuracao real; falha se algo estiver invalido
        new CacheConfig().cacheManager(lerDoApplicationYml());
    }
}
