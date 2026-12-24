package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;

/** Parametros exclusivos da modalidade TRADICIONAL. */
@Schema(description = "Parametros para iniciar uma partida tradicional")
public record ParametrosTradicionalRequest(
        @Schema(description = "Id da categoria das perguntas. Obrigatorio no modo TRADICIONAL",
                example = "1", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        Long categoriaId,

        @Schema(description = "Quantidade de perguntas. Ausente = padrao do servidor (10); maximo 30",
                example = "10", minimum = "1", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        @Min(1) Integer quantidadePerguntas
) implements ParametrosPartidaRequest {
}
