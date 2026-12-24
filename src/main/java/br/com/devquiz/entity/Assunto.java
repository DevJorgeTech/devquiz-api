package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeAuditavel;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Conceito tecnico especifico, como JVM, Threads ou Kafka (RN011).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "ASSUNTO")
public class Assunto extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_ASSUNTO")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_CATEGORIA", nullable = false)
    private Categoria categoria;

    @NotBlank
    @Size(max = 120)
    @Column(name = "NM_ASSUNTO", nullable = false, length = 120)
    private String nome;

    @Size(max = 500)
    @Column(name = "DS_ASSUNTO", length = 500)
    private String descricao;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;
}
