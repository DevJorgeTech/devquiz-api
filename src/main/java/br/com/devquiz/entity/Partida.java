package br.com.devquiz.entity;

import br.com.devquiz.entity.base.EntidadeCriacao;
import br.com.devquiz.entity.enums.StatusPartida;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Sessao de jogo realizada por um usuario.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "PARTIDA")
public class Partida extends EntidadeCriacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_PARTIDA")
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_USUARIO", nullable = false)
    private Usuario usuario;

    /** Nivel de dificuldade selecionado para a partida (RF011). */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_NIVEL_DIFICULDADE", nullable = false)
    private NivelDificuldade nivelDificuldade;

    @Column(name = "DT_INICIO", nullable = false)
    private LocalDateTime dataInicio;

    @Column(name = "DT_FIM")
    private LocalDateTime dataFim;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "DS_STATUS", nullable = false, length = 20)
    private StatusPartida status = StatusPartida.EM_ANDAMENTO;

    /** Modo de jogo em que a partida foi gerada (MODO_PARTIDA). */
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_MODO_PARTIDA", nullable = false)
    private ModoPartida modoPartida;

    /** Criterios de selecao aplicados na geracao (JSON versionado). Nulo em partidas anteriores a V3. */
    @Lob
    @Column(name = "DS_CRITERIOS_SELECAO")
    private String criteriosSelecao;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "NR_PONTUACAO_TOTAL", nullable = false, precision = 10, scale = 2)
    private BigDecimal pontuacaoTotal = BigDecimal.ZERO;

    @OneToMany(mappedBy = "partida", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC")
    private List<PartidaPergunta> perguntas = new ArrayList<>();

    @PrePersist
    protected void preencherDataInicio() {
        if (dataInicio == null) {
            dataInicio = LocalDateTime.now();
        }
    }

    public void adicionarPergunta(PartidaPergunta partidaPergunta) {
        partidaPergunta.setPartida(this);
        perguntas.add(partidaPergunta);
    }
}
