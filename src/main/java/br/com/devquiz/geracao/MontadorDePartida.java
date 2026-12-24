package br.com.devquiz.geracao;

import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.PartidaPergunta;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.random.RandomGenerator;

/**
 * Passo final de qualquer geracao: mistura as perguntas (RN056), numera de 1 a N, liga-as a
 * partida e registra o modo e os criterios aplicados. Independe do modo de jogo.
 */
@Component
@RequiredArgsConstructor
public class MontadorDePartida {

    private final RandomGenerator random;

    public Partida montar(ParametrosGeracao parametros, List<PartidaPergunta> perguntas, CriteriosSelecao criterios) {
        List<PartidaPergunta> misturadas = new ArrayList<>(perguntas);
        Collections.shuffle(misturadas, random); // niveis misturados na ordem de apresentacao

        Partida partida = new Partida();
        partida.setModoPartida(parametros.modoPartida());
        partida.setUsuario(parametros.usuario());
        partida.setNivelDificuldade(parametros.nivel());
        partida.setCriteriosSelecao(criterios.toJson());
        for (int i = 0; i < misturadas.size(); i++) {
            misturadas.get(i).setOrdem(i + 1);
            partida.adicionarPergunta(misturadas.get(i));
        }
        return partida;
    }
}
