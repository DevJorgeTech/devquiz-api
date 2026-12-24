package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Resultado da resposta a uma pergunta")
public record ResultadoRespostaResponse(
        @Schema(description = "Id da pergunta dentro da partida", example = "10") Long partidaPerguntaId,
        @Schema(description = "Alternativa escolhida pelo jogador", example = "123") Long alternativaSelecionadaId,
        @Schema(description = "Indica se o jogador acertou", example = "true") Boolean correta,
        @Schema(description = "Pontos obtidos (nível original da pergunta; 0 se errou)", example = "20.00") BigDecimal pontosObtidos,
        @Schema(description = "Alternativa correta da pergunta", example = "123") Long alternativaCorretaId,
        @Schema(description = "Data e hora da resposta") LocalDateTime dataResposta) {
}
