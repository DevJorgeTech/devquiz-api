package br.com.devquiz.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Metadados da documentacao OpenAPI. A UI fica em /swagger-ui.html e o contrato em /v3/api-docs
 * (desativaveis por DEVQUIZ_SWAGGER_ENABLED=false).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI devQuizOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("DevQuiz API")
                        .version("v1")
                        .description("""
                                API do jogador do DevQuiz: catálogo, partidas, histórico e desempenho.

                                **Atenção:** enquanto a autenticação não existe, o `usuarioId` é informado \
                                no corpo ou na URL. Essa identificação é temporária e será substituída pelo \
                                usuário autenticado (Spring Security). Não exponha esta API publicamente."""))
                .tags(List.of(
                        new Tag().name("Catálogo").description("Categorias e níveis de dificuldade para montar uma partida"),
                        new Tag().name("Partidas").description("Iniciar, responder, finalizar e consultar partidas"),
                        new Tag().name("Histórico e desempenho").description("Partidas anteriores e desempenho do jogador")));
    }
}
