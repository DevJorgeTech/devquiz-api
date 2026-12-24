package br.com.devquiz.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Snapshot de cada opcao efetivamente exibida ao jogador em uma pergunta da partida
 * (RN033, RN042). A mesma alternativa nao se repete na mesma pergunta (RN035) por causa da PK.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "PARTIDA_PERGUNTA_ALTERNATIVA")
public class PartidaPerguntaAlternativa {

    @EmbeddedId
    private PartidaPerguntaAlternativaId id = new PartidaPerguntaAlternativaId();

    @NotNull
    @MapsId("idPartidaPergunta")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PARTIDA_PERGUNTA", nullable = false)
    private PartidaPergunta partidaPergunta;

    @NotNull
    @MapsId("idAlternativa")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ALTERNATIVA", nullable = false)
    private Alternativa alternativa;

    @NotNull
    @Positive
    @Column(name = "NR_ORDEM_EXIBICAO", nullable = false)
    private Integer ordemExibicao;

    @NotBlank
    @Lob
    @Column(name = "DS_ALTERNATIVA_SNAPSHOT", nullable = false)
    private String descricaoSnapshot;

    @NotNull
    @Column(name = "FL_CORRETA_SNAPSHOT", nullable = false)
    private Boolean corretaSnapshot;

    /** Scores da associacao pergunta/alternativa no momento da partida. Nulos em partidas anteriores a V3. */
    @Column(name = "NR_COMPATIBILIDADE_SNAPSHOT", precision = 5, scale = 2)
    private BigDecimal compatibilidadeSnapshot;

    @Column(name = "NR_DIFICULDADE_SNAPSHOT", precision = 5, scale = 2)
    private BigDecimal dificuldadeSnapshot;
}
