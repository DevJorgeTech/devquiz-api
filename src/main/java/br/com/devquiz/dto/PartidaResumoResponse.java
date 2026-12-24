package br.com.devquiz.dto;

import br.com.devquiz.entity.enums.StatusPartida;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Linha do historico de partidas. Instanciada diretamente por consulta JPQL. */
@Schema(description = "Resumo de uma partida do histórico")
public record PartidaResumoResponse(
        @Schema(description = "Id da partida", example = "1") Long id,
        @Schema(description = "Código do modo de jogo da partida", example = "TRADICIONAL") String modo,
        @Schema(description = "Nome do nível escolhido", example = "Médio") String nivelDificuldade,
        @Schema(description = "Situação da partida") StatusPartida status,
        @Schema(description = "Início da partida") LocalDateTime dataInicio,
        @Schema(description = "Fim da partida (nulo enquanto em andamento)", nullable = true) LocalDateTime dataFim,
        @Schema(description = "Pontuação total", example = "60.00") BigDecimal pontuacaoTotal,
        @Schema(description = "Total de perguntas", example = "10") Long totalPerguntas,
        @Schema(description = "Perguntas acertadas", example = "6") Long acertos) {
}
