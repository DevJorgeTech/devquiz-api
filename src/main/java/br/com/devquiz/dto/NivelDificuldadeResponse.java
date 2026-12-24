package br.com.devquiz.dto;

import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Nível de dificuldade e a pontuação concedida por acerto")
public record NivelDificuldadeResponse(
        @Schema(description = "Identificador do nível", example = "2") Long id,
        @Schema(description = "Nome de exibição", example = "Médio") String nome,
        @Schema(description = "Identificador do nível no código da API", example = "MEDIO") NivelDificuldadeTipo tipo,
        @Schema(description = "Pontos concedidos ao acertar uma pergunta deste nível", example = "20.00") BigDecimal pontosAcerto,
        @Schema(description = "Descrição dos critérios do nível") String descricao) {

    public static NivelDificuldadeResponse de(NivelDificuldade nivel) {
        return new NivelDificuldadeResponse(nivel.getId(), nivel.getNome(), nivel.tipo(),
                nivel.getPontosAcerto(), nivel.getDescricao());
    }
}
