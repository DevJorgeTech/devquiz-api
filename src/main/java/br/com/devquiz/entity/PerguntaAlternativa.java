package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeCriacao;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Associacao entre pergunta e alternativa. E aqui que ficam a veracidade (RN021) e os
 * scores independentes de compatibilidade e dificuldade, de 0 a 100 (RN019 a RN024).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "PERGUNTA_ALTERNATIVA",
        uniqueConstraints = @UniqueConstraint(
                name = "UK_PERGUNTA_ALTERNATIVA",
                columnNames = {"ID_PERGUNTA", "ID_ALTERNATIVA"}))
public class PerguntaAlternativa extends EntidadeCriacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PERGUNTA_ALTERNATIVA")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PERGUNTA", nullable = false)
    private Pergunta pergunta;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ALTERNATIVA", nullable = false)
    private Alternativa alternativa;

    @NotNull
    @Column(name = "FL_CORRETA", nullable = false)
    private Boolean correta;

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Column(name = "NR_COMPATIBILIDADE", nullable = false, precision = 5, scale = 2)
    private BigDecimal compatibilidade;

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("100.00")
    @Column(name = "NR_DIFICULDADE", nullable = false, precision = 5, scale = 2)
    private BigDecimal dificuldade;
}
