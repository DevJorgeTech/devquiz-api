package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

/**
 * Pergunta de uma partida. O campo {@code resposta} so e preenchido depois que o jogador
 * responde; antes disso a alternativa correta nao e revelada.
 */
@Schema(description = "Pergunta de uma partida, com as opções apresentadas")
public record PartidaPerguntaResponse(
        @Schema(description = "Id da pergunta dentro da partida (usar na rota de resposta)", example = "10") Long id,
        @Schema(description = "Posição da pergunta na partida, começando em 1", example = "1") Integer ordem,
        @Schema(description = "Enunciado da pergunta") String enunciado,
        @Schema(description = "Nível original da pergunta", example = "Médio") String nivel,
        @Schema(description = "Pontos concedidos ao acertar esta pergunta", example = "20.00") BigDecimal pontos,
        @Schema(description = "Opções embaralhadas (1 correta + 4 incorretas)") List<AlternativaApresentadaResponse> alternativas,
        @Schema(description = "Resultado, preenchido somente depois que a pergunta é respondida", nullable = true)
        ResultadoRespostaResponse resposta) {
}
