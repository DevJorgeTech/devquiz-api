package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeAuditavel;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Participante do sistema. A estrategia de autenticacao ainda nao foi definida
 * (ver observacao 6 do DDL); {@code senhaHash} deve conter somente hash seguro.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "USUARIO")
public class Usuario extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_USUARIO")
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(name = "NM_USUARIO", nullable = false, length = 100)
    private String nome;

    @NotBlank
    @Email
    @Size(max = 254)
    @Column(name = "DS_EMAIL", nullable = false, length = 254)
    private String email;

    @NotBlank
    @Size(max = 255)
    @Column(name = "DS_SENHA_HASH", nullable = false, length = 255)
    private String senhaHash;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;
}
