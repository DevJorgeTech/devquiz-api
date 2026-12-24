package br.com.devquiz.dto;

import br.com.devquiz.entity.PartidaPerguntaAlternativa;
import io.swagger.v3.oas.annotations.media.Schema;

/** Opcao exibida ao jogador. Nao informa se e a correta. */
@Schema(description = "Opção exibida ao jogador. Não informa se é a correta")
public record AlternativaApresentadaResponse(
        @Schema(description = "Id da alternativa (usar em ResponderRequest.alternativaId)", example = "123") Long id,
        @Schema(description = "Posição de exibição, começando em 1", example = "1") Integer ordem,
        @Schema(description = "Texto da alternativa") String texto) {

    public static AlternativaApresentadaResponse de(PartidaPerguntaAlternativa apresentada) {
        return new AlternativaApresentadaResponse(apresentada.getAlternativa().getId(),
                apresentada.getOrdemExibicao(), apresentada.getDescricaoSnapshot());
    }
}
