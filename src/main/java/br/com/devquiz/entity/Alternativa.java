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
 * Afirmacao reutilizavel da base global (RN013, ARQ001). Nao possui veracidade nem scores:
 * esses dados pertencem a {@link PerguntaAlternativa}.
 *
 * <p>Nao ha colecao inversa de perguntas de proposito: a base de alternativas e grande e as
 * consultas devem partir das tabelas de relacionamento (RNF011, RNF012).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ALTERNATIVA")
public class Alternativa extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ALTERNATIVA")
    private Long id;

    @NotBlank
    @Lob
    @Column(name = "DS_ALTERNATIVA", nullable = false)
    private String descricao;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;

    @ManyToMany
    @JoinTable(name = "ALTERNATIVA_ASSUNTO",
            joinColumns = @JoinColumn(name = "ID_ALTERNATIVA"),
            inverseJoinColumns = @JoinColumn(name = "ID_ASSUNTO"))
    private Set<Assunto> assuntos = new HashSet<>();

}
