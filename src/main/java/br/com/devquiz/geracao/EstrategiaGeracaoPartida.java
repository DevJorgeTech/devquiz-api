package br.com.devquiz.geracao;

import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.enums.ModoJogo;

/**
 * Strategy: define COMO as perguntas de um modo de jogo sao escolhidas e a partida e montada.
 *
 * <p>Cada implementacao e um bean Spring que declara o seu {@link ModoJogo}; a
 * {@link EstrategiaGeracaoFactory} as registra automaticamente. Uma estrategia apenas gera a
 * partida em memoria: nao valida a requisicao e nao persiste.
 */
public interface EstrategiaGeracaoPartida {

    /** Modo de jogo atendido por esta estrategia (um bean por modo). */
    ModoJogo modo();

    /**
     * @return partida completa (perguntas ordenadas e alternativas apresentadas), ainda nao persistida
     * @throws br.com.devquiz.exception.RegraNegocioException se os criterios nao puderem ser
     *         atendidos por completo (nenhuma partida incompleta e criada)
     */
    Partida gerar(ParametrosGeracao parametros);
}
