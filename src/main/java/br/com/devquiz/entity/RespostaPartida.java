package br.com.devquiz.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Resposta do jogador a uma pergunta da partida (RN036: uma resposta por ocorrencia).
 *
 * <p>A FK composta (ID_PARTIDA_PERGUNTA, ID_ALTERNATIVA) para PARTIDA_PERGUNTA_ALTERNATIVA
 * garante no banco que a alternativa escolhida foi apresentada (RN043); no JPA os dois lados
 * sao mapeados como associacoes simples.
 */
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "RESPOSTA_PARTIDA")
public class RespostaPartida {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID_RESPOSTA_PARTIDA")
    private Long id;

    @NotNull
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_PARTIDA_PERGUNTA", nullable = false, unique = true)
    private PartidaPergunta partidaPergunta;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ID_ALTERNATIVA", nullable = false)
    private Alternativa alternativa;

    @NotNull
    @Column(name = "FL_CORRETA", nullable = false)
    private Boolean correta;

    @NotNull
    @DecimalMin("0.00")
    @Column(name = "NR_PONTOS_OBTIDOS", nullable = false, precision = 8, scale = 2)
    private BigDecimal pontosObtidos = BigDecimal.ZERO;

    @Column(name = "DT_RESPOSTA", nullable = false)
    private LocalDateTime dataResposta;

    @PrePersist
    protected void preencherDataResposta() {
        if (dataResposta == null) {
            dataResposta = LocalDateTime.now();
        }
    }
}
