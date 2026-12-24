package br.com.devquiz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

/**
 * Chave composta de PARTIDA_PERGUNTA_ALTERNATIVA (PK_PP_ALTERNATIVA).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class PartidaPerguntaAlternativaId implements Serializable {

    @Column(name = "ID_PARTIDA_PERGUNTA")
    private Long idPartidaPergunta;

    @Column(name = "ID_ALTERNATIVA")
    private Long idAlternativa;
}
