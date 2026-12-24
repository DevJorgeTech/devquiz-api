package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Resposta do jogador a uma pergunta")
public record ResponderRequest(
        @Schema(description = "Id da alternativa escolhida (campo `alternativas[].id` da pergunta)",
                example = "123", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull Long alternativaId) {
}
