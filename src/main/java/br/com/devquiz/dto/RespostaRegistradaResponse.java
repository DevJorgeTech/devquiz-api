package br.com.devquiz.dto;

import br.com.devquiz.entity.enums.StatusPartida;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Resposta registrada e situação atual da partida")
public record RespostaRegistradaResponse(
        @Schema(description = "Resultado da pergunta respondida") ResultadoRespostaResponse resultado,
        @Schema(description = "Pontuação acumulada da partida", example = "20.00") BigDecimal pontuacaoTotal,
        @Schema(description = "Perguntas já respondidas", example = "1") int perguntasRespondidas,
        @Schema(description = "Total de perguntas da partida", example = "10") int totalPerguntas,
        @Schema(description = "Verdadeiro quando esta foi a última pergunta e a partida foi finalizada", example = "false") boolean partidaFinalizada,
        @Schema(description = "Situação da partida após a resposta") StatusPartida statusPartida) {
}
