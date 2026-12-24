package br.com.devquiz.selecao;

import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static br.com.devquiz.entity.enums.NivelDificuldadeTipo.DIFICIL;
import static br.com.devquiz.entity.enums.NivelDificuldadeTipo.FACIL;
import static br.com.devquiz.entity.enums.NivelDificuldadeTipo.MEDIO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DistribuicaoPerguntasTest {

    @Test
    void partidaFacilTemSoPerguntasFaceis() {
        assertEquals(Map.of(FACIL, 7), DistribuicaoPerguntas.calcular(FACIL, 7));
    }

    @Test
    void partidaMediaTemSoPerguntasMedias() {
        assertEquals(Map.of(MEDIO, 10), DistribuicaoPerguntas.calcular(MEDIO, 10));
    }

    @Test
    void partidaDificilTem40PorCentoMediasE60PorCentoDificeis() {
        assertEquals(Map.of(MEDIO, 4, DIFICIL, 6), DistribuicaoPerguntas.calcular(DIFICIL, 10));
        assertEquals(Map.of(MEDIO, 2, DIFICIL, 3), DistribuicaoPerguntas.calcular(DIFICIL, 5));
    }

    @Test
    void sobrasVaoParaOMaiorResto() {
        assertEquals(Map.of(MEDIO, 3, DIFICIL, 4), DistribuicaoPerguntas.calcular(DIFICIL, 7)); // 2,8 e 4,2
        assertEquals(Map.of(MEDIO, 0, DIFICIL, 1), DistribuicaoPerguntas.calcular(DIFICIL, 1)); // 0,4 e 0,6
        assertEquals(Map.of(MEDIO, 1, DIFICIL, 1), DistribuicaoPerguntas.calcular(DIFICIL, 2)); // 0,8 e 1,2
    }

    @Test
    void totalSempreEhRespeitado() {
        for (NivelDificuldadeTipo nivel : NivelDificuldadeTipo.values()) {
            for (int total = 1; total <= 30; total++) {
                int soma = DistribuicaoPerguntas.calcular(nivel, total).values().stream().mapToInt(i -> i).sum();
                assertEquals(total, soma);
            }
        }
    }

    @Test
    void rejeitaTotalInvalido() {
        assertThrows(IllegalArgumentException.class, () -> DistribuicaoPerguntas.calcular(FACIL, 0));
    }
}
