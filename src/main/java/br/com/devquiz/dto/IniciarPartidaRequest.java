package br.com.devquiz.dto;

import br.com.devquiz.entity.enums.ModoJogo;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

/**
 * Requisicao para iniciar uma partida. O campo {@code modo} e obrigatorio e identifica
 * o subtipo de {@code parametros}.
 */
@Schema(description = "Dados para iniciar uma partida")
public record IniciarPartidaRequest(
        @Schema(description = "Modo de jogo", example = "TRADICIONAL",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull ModoJogo modo,

        @Schema(description = "Id do jogador. Temporario: sera substituido pelo usuario autenticado quando "
                + "o Spring Security for implementado", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long usuarioId,

        @Schema(description = "Id do nivel de dificuldade da partida (veja GET /api/niveis-dificuldade)",
                example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long nivelDificuldadeId,

        @Schema(description = "Parametros especificos do modo selecionado",
                oneOf = {ParametrosTradicionalRequest.class}, requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @Valid
        @JsonTypeInfo(
                use = JsonTypeInfo.Id.NAME,
                include = JsonTypeInfo.As.EXTERNAL_PROPERTY,
                property = "modo"
        )
        ParametrosPartidaRequest parametros
) {
}
