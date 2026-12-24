package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeCriacao;
import br.com.devquiz.entity.enums.ModoJogo;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Optional;

/**
 * Modo de jogo (tabela de dominio, V3). O {@code codigo} e estavel e igual ao nome do enum
 * {@link ModoJogo}; um modo so e oferecido quando a aplicacao possui estrategias de validacao e geracao.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "MODO_PARTIDA")
public class ModoPartida extends EntidadeCriacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_MODO_PARTIDA")
    private Long id;

    @NotBlank
    @Size(max = 30)
    @Column(name = "CD_MODO", nullable = false, length = 30)
    private String codigo;

    @NotBlank
    @Size(max = 60)
    @Column(name = "NM_MODO", nullable = false, length = 60)
    private String nome;

    @Size(max = 300)
    @Column(name = "DS_MODO", length = 300)
    private String descricao;

    @NotNull
    @Column(name = "FL_ATIVO", nullable = false)
    private Boolean ativo = Boolean.TRUE;

    /** Modo correspondente na aplicacao; vazio se o codigo nao for conhecido por ela. */
    public Optional<ModoJogo> modoJogo() {
        return ModoJogo.deCodigo(codigo);
    }
}
