package br.com.devquiz.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Desempenho do usuário por categoria e nível")
public record DesempenhoResponse(
        @Schema(description = "Id do usuário", example = "1") Long usuarioId,
        @Schema(description = "Desempenho por categoria e nível") List<DesempenhoItemResponse> itens) {
}
