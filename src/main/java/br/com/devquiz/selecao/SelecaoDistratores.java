package br.com.devquiz.selecao;

import br.com.devquiz.entity.enums.NivelDificuldadeTipo;

import java.util.List;
import java.util.Optional;

/**
 * Estrategia de escolha das alternativas incorretas de uma pergunta. Novas estrategias
 * (por exemplo, baseadas no desempenho do jogador) podem substituir a implementacao atual
 * sem alterar o restante do dominio (RNF008).
 */
public interface SelecaoDistratores {

    /**
     * @param candidatos alternativas incorretas disponiveis para a pergunta
     * @param nivel      nivel de dificuldade da partida
     * @param quantidade quantidade de distratores desejada
     * @return exatamente {@code quantidade} candidatos distintos que atendem aos criterios do
     *         nivel, ou vazio se nao houver candidatos suficientes (a pergunta e inelegivel)
     */
    Optional<List<CandidatoAlternativa>> selecionar(List<CandidatoAlternativa> candidatos,
                                                    NivelDificuldadeTipo nivel,
                                                    int quantidade);
}
