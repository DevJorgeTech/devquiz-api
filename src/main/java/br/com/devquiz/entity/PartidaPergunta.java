package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeCriacao;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Ocorrencia de uma pergunta dentro de uma partida. Guarda a alternativa correta sorteada
 * (RN027, RN028, RN032) e snapshots do enunciado, do nivel e dos pontos (RN041, RN042).
 *
 * <p>A FK composta (ID_PERGUNTA, ID_ALTERNATIVA_CORRETA) existe apenas no banco; no JPA os dois
 * lados sao mapeados como associacoes simples.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "PARTIDA_PERGUNTA")
public class PartidaPergunta extends EntidadeCriacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PARTIDA_PERGUNTA")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PARTIDA", nullable = false)
    private Partida partida;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PERGUNTA", nullable = false)
    private Pergunta pergunta;

    @NotNull
    @Positive
    @Column(name = "NR_ORDEM", nullable = false)
    private Integer ordem;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ALTERNATIVA_CORRETA", nullable = false)
    private Alternativa alternativaCorreta;

    @NotBlank
    @Lob
    @Column(name = "DS_PERGUNTA_SNAPSHOT", nullable = false)
    private String descricaoSnapshot;

    @NotBlank
    @Size(max = 30)
    @Column(name = "NM_NIVEL_SNAPSHOT", nullable = false, length = 30)
    private String nomeNivelSnapshot;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "NR_PONTOS_SNAPSHOT", nullable = false, precision = 8, scale = 2)
    private BigDecimal pontosSnapshot;

    @OneToMany(mappedBy = "partidaPergunta", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordemExibicao ASC")
    private List<PartidaPerguntaAlternativa> alternativasApresentadas = new ArrayList<>();

    public void adicionarAlternativaApresentada(PartidaPerguntaAlternativa apresentada) {
        apresentada.setPartidaPergunta(this);
        alternativasApresentadas.add(apresentada);
    }
}
