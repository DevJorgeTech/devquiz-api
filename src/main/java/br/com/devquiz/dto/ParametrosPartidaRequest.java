package br.com.devquiz.dto;

import com.fasterxml.jackson.annotation.JsonSubTypes;

/**
 * Contrato-base dos parametros especificos de cada modalidade de partida.
 *
 * <p>O subtipo concreto e identificado pelo campo {@code modo} da requisicao externa.
 */
@JsonSubTypes({
        @JsonSubTypes.Type(value = ParametrosTradicionalRequest.class, name = "TRADICIONAL")
})
public sealed interface ParametrosPartidaRequest permits ParametrosTradicionalRequest {
}
