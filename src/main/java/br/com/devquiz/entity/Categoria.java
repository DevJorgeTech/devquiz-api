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
 * Agrupamento amplo de perguntas (RN011).
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "CATEGORIA")
public class Categoria extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_CATEGORIA")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(name = "NM_CATEGORIA", nullable = false, length = 100)
    private String nome;

    @Size(max = 500)
    @Column(name = "DS_CATEGORIA", length = 500)
    private String descricao;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;
}
