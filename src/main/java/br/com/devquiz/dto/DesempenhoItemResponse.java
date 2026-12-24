package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Schema(description = "Desempenho em uma combinação de categoria e nível de dificuldade")
public record DesempenhoItemResponse(
        @Schema(description = "Id da categoria da pergunta", example = "1") Long categoriaId,
        @Schema(description = "Nome da categoria", example = "Java") String categoria,
        @Schema(description = "Nível de dificuldade escolhido na partida", example = "Médio") String nivelDificuldade,
        @Schema(description = "Perguntas respondidas", example = "20") long respondidas,
        @Schema(description = "Perguntas acertadas", example = "14") long acertos,
        @Schema(description = "Taxa de acerto em porcentagem (0 a 100)", example = "70.00") BigDecimal taxaAcertoPercentual,
        @Schema(description = "Pontos obtidos", example = "280.00") BigDecimal pontos) {

    public static DesempenhoItemResponse de(DesempenhoProjecao p) {
        long respondidas = p.respondidas() == null ? 0 : p.respondidas();
        long acertos = p.acertos() == null ? 0 : p.acertos();
        BigDecimal taxa = respondidas == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(acertos * 100L).divide(BigDecimal.valueOf(respondidas), 2, RoundingMode.HALF_UP);
        return new DesempenhoItemResponse(p.categoriaId(), p.categoria(), p.nivelDificuldade(),
                respondidas, acertos, taxa, p.pontos() == null ? BigDecimal.ZERO : p.pontos());
    }
}
