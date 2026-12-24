package br.com.devquiz.dto;

import br.com.devquiz.entity.enums.StatusPartida;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Partida com suas perguntas")
public record PartidaResponse(
        @Schema(description = "Id da partida", example = "1") Long id,
        @Schema(description = "Código do modo de jogo da partida (veja GET /api/modos-jogo)", example = "TRADICIONAL") String modo,
        @Schema(description = "Situação da partida") StatusPartida status,
        @Schema(description = "Nível de dificuldade escolhido para a partida") NivelDificuldadeResponse nivelDificuldade,
        @Schema(description = "Início da partida") LocalDateTime dataInicio,
        @Schema(description = "Fim da partida (nulo enquanto em andamento)", nullable = true) LocalDateTime dataFim,
        @Schema(description = "Pontuação acumulada", example = "40.00") BigDecimal pontuacaoTotal,
        @Schema(description = "Total de perguntas da partida", example = "10") int totalPerguntas,
        @Schema(description = "Perguntas já respondidas", example = "3") int perguntasRespondidas,
        @Schema(description = "Perguntas na ordem de apresentação") List<PartidaPerguntaResponse> perguntas) {
}
