package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeAuditavel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

/**
 * Enunciado apresentado aos jogadores (RN001). As alternativas e a veracidade de cada
 * uma sao definidas exclusivamente por {@link PerguntaAlternativa} (RN005, ARQ003).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "PERGUNTA")
public class Pergunta extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PERGUNTA")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ASSUNTO", nullable = false)
    private Assunto assunto;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_NIVEL_DIFICULDADE", nullable = false)
    private NivelDificuldade nivelDificuldade;

    @NotBlank
    @Lob
    @Column(name = "DS_PERGUNTA", nullable = false)
    private String descricao;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;

    @OneToMany(mappedBy = "pergunta", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<PerguntaAlternativa> alternativas = new HashSet<>();

    public void adicionarAlternativa(PerguntaAlternativa associacao) {
        associacao.setPergunta(this);
        alternativas.add(associacao);
    }

    public void removerAlternativa(PerguntaAlternativa associacao) {
        alternativas.remove(associacao);
    }
}
