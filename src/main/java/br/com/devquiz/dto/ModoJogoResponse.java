package br.com.devquiz.dto;

import br.com.devquiz.entity.ModoPartida;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Modo de jogo disponível para iniciar uma partida")
public record ModoJogoResponse(
        @Schema(description = "Código do modo (valor do campo `modo` em POST /api/partidas)", example = "TRADICIONAL") String codigo,
        @Schema(description = "Nome de exibição", example = "Tradicional") String nome,
        @Schema(description = "Descrição do modo") String descricao) {

    public static ModoJogoResponse de(ModoPartida modo) {
        return new ModoJogoResponse(modo.getCodigo(), modo.getNome(), modo.getDescricao());
    }
}
