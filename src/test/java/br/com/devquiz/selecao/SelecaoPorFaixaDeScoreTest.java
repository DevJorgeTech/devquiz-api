package br.com.devquiz.selecao;

import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SelecaoPorFaixaDeScoreTest {

    private final SelecaoPorFaixaDeScore selecao = new SelecaoPorFaixaDeScore(new Random(42));

    private static CandidatoAlternativa c(long id, int compat, int dif) {
        return new CandidatoAlternativa(id, BigDecimal.valueOf(compat), BigDecimal.valueOf(dif));
    }

    private static Set<Long> ids(Optional<List<CandidatoAlternativa>> resultado) {
        return resultado.orElseThrow().stream().map(CandidatoAlternativa::alternativaId).collect(Collectors.toSet());
    }

    @Test
    void facilSoUsaCandidatosDentroDasFaixas() {
        var candidatos = List.of(c(1, 60, 10), c(2, 70, 30), c(3, 55, 20),
                c(4, 95, 90), c(5, 20, 95), c(6, 60, 50));

        assertEquals(Set.of(1L, 2L, 3L), ids(selecao.selecionar(candidatos, NivelDificuldadeTipo.FACIL, 3)));
    }

    @Test
    void medioUsaFaixasNovas() {
        // compatibilidade 75-90 e dificuldade 30-75
        var candidatos = List.of(c(1, 75, 30), c(2, 90, 75), c(3, 80, 50),
                c(4, 74, 50), c(5, 80, 29), c(6, 91, 50), c(7, 80, 76));

        assertEquals(Set.of(1L, 2L, 3L), ids(selecao.selecionar(candidatos, NivelDificuldadeTipo.MEDIO, 3)));
    }

    @Test
    void dificilUsaFaixasNovas() {
        // compatibilidade 85-100 e dificuldade 60-100
        var candidatos = List.of(c(1, 85, 60), c(2, 100, 100), c(3, 92, 80),
                c(4, 84, 80), c(5, 90, 59), c(6, 60, 90));

        assertEquals(Set.of(1L, 2L, 3L), ids(selecao.selecionar(candidatos, NivelDificuldadeTipo.DIFICIL, 3)));
    }

    @Test
    void naoCompletaComCandidatosForaDosCriterios() {
        var candidatos = List.of(c(1, 60, 10), c(2, 70, 30), c(3, 99, 99));

        assertTrue(selecao.selecionar(candidatos, NivelDificuldadeTipo.FACIL, 3).isEmpty());
    }

    @Test
    void escolheAleatoriamenteEntreElegiveis() {
        var candidatos = List.of(c(1, 60, 10), c(2, 61, 11), c(3, 62, 12), c(4, 63, 13), c(5, 64, 14), c(6, 65, 15));

        Set<Set<Long>> combinacoes = new java.util.HashSet<>();
        for (int i = 0; i < 50; i++) {
            combinacoes.add(ids(selecao.selecionar(candidatos, NivelDificuldadeTipo.FACIL, 4)));
        }
        assertTrue(combinacoes.size() > 1);
    }
}
