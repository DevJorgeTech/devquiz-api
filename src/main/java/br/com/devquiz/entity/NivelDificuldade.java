package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeCriacao;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Nivel de dificuldade (Fácil, Médio, Difícil) e pontos concedidos por acerto (RN045).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "NIVEL_DIFICULDADE")
public class NivelDificuldade extends EntidadeCriacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_NIVEL_DIFICULDADE")
    private Long id;

    @NotBlank
    @Size(max = 30)
    @Column(name = "NM_NIVEL", nullable = false, length = 30)
    private String nome;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "NR_PONTOS_ACERTO", nullable = false, precision = 8, scale = 2)
    private BigDecimal pontosAcerto;

    @Size(max = 300)
    @Column(name = "DS_NIVEL", length = 300)
    private String descricao;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;

    /** Tipo Java (FACIL, MEDIO, DIFICIL) correspondente ao nome gravado no banco. */
    public NivelDificuldadeTipo tipo() {
        return NivelDificuldadeTipo.deNomeExibicao(nome);
    }
}
