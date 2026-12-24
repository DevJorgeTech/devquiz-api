package br.com.devquiz.entity.enums;

import java.util.Arrays;
import java.util.Optional;

/**
 * Modo de jogo que a aplicacao sabe gerar. Cada valor corresponde a uma linha da tabela
 * MODO_PARTIDA (coluna CD_MODO, igual ao {@link #name()}) e a uma {@code EstrategiaGeracaoPartida},
 * escolhida pela {@code EstrategiaGeracaoFactory}.
 *
 * <p>Hoje existe apenas a partida tradicional. O passo a passo para incluir um novo modo esta em
 * {@code docs/MODOS_DE_JOGO.md}.
 */
public enum ModoJogo {
    TRADICIONAL;

    /** Resolve o modo a partir do codigo gravado em MODO_PARTIDA.CD_MODO; vazio se a aplicacao nao o conhece. */
    public static Optional<ModoJogo> deCodigo(String codigo) {
        return Arrays.stream(values()).filter(modo -> modo.name().equals(codigo)).findFirst();
    }
}
