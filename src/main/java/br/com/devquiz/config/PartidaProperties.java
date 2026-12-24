package br.com.devquiz.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Parametros de geracao de partidas (a SPEC nao fixa esses valores).
 *
 * @param alternativasPorPergunta total de opcoes por pergunta (1 correta + demais distratores)
 * @param perguntasPadrao         perguntas por partida quando o cliente nao informa
 * @param perguntasMaximo         limite de perguntas por partida
 */
@ConfigurationProperties(prefix = "devquiz.partida")
public record PartidaProperties(
        @DefaultValue("5") int alternativasPorPergunta,
        @DefaultValue("10") int perguntasPadrao,
        @DefaultValue("30") int perguntasMaximo) {

    /** Distratores por pergunta: todas as opcoes, exceto a correta. */
    public int distratoresPorPergunta() {
        return alternativasPorPergunta - 1;
    }

    public PartidaProperties {
        if (alternativasPorPergunta < 2) {
            throw new IllegalArgumentException("devquiz.partida.alternativas-por-pergunta deve ser >= 2");
        }
        if (perguntasPadrao < 1 || perguntasMaximo < perguntasPadrao) {
            throw new IllegalArgumentException(
                    "devquiz.partida.perguntas-padrao deve ser >= 1 e <= perguntas-maximo");
        }
    }
}
