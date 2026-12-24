package br.com.devquiz.selecao;

import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo.ParteDistribuicao;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula quantas perguntas de cada nivel compoem uma partida, a partir do nivel da partida.
 * Regra do metodo dos maiores restos: o total e sempre respeitado e as sobras vao para a parte
 * com maior resto (empate: a que aparece primeiro na distribuicao).
 */
public final class DistribuicaoPerguntas {

    private DistribuicaoPerguntas() {
    }

    public static Map<NivelDificuldadeTipo, Integer> calcular(NivelDificuldadeTipo nivelPartida, int total) {
        if (total < 1) {
            throw new IllegalArgumentException("O total de perguntas deve ser >= 1");
        }
        List<ParteDistribuicao> partes = nivelPartida.distribuicaoPerguntas();
        int[] base = new int[partes.size()];
        int[] resto = new int[partes.size()];
        int somaBase = 0;
        for (int i = 0; i < partes.size(); i++) {
            int numerador = total * partes.get(i).percentual();
            base[i] = numerador / 100;
            resto[i] = numerador % 100;
            somaBase += base[i];
        }
        for (int sobra = total - somaBase; sobra > 0; sobra--) {
            int melhor = 0;
            for (int i = 1; i < partes.size(); i++) {
                if (resto[i] > resto[melhor]) {
                    melhor = i;
                }
            }
            base[melhor]++;
            resto[melhor] = -1; // cada parte recebe no maximo uma sobra
        }
        Map<NivelDificuldadeTipo, Integer> resultado = new LinkedHashMap<>();
        for (int i = 0; i < partes.size(); i++) {
            resultado.put(partes.get(i).nivelPergunta(), base[i]);
        }
        return resultado;
    }
}
