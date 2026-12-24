package br.com.devquiz.geracao;

import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static br.com.devquiz.entity.enums.NivelDificuldadeTipo.DIFICIL;
import static br.com.devquiz.entity.enums.NivelDificuldadeTipo.MEDIO;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CriteriosSelecaoTest {

    @Test
    void serializaOsCriteriosDaPartidaDificil() {
        Map<NivelDificuldadeTipo, Integer> distribuicao = new LinkedHashMap<>();
        distribuicao.put(MEDIO, 4);
        distribuicao.put(DIFICIL, 6);

        CriteriosSelecao criterios = new CriteriosSelecao(CriteriosSelecao.VERSAO_ATUAL, ModoJogo.TRADICIONAL,
                DIFICIL, 10, 5, List.of(1L), distribuicao,
                DIFICIL.faixaCompatibilidade(), DIFICIL.faixaDificuldade());

        assertEquals("{\"versao\":1,\"modo\":\"TRADICIONAL\",\"nivelPartida\":\"DIFICIL\",\"quantidade\":10,"
                + "\"alternativasPorPergunta\":5,\"categoriaIds\":[1],"
                + "\"distribuicaoNiveis\":{\"MEDIO\":4,\"DIFICIL\":6},"
                + "\"faixasDistratores\":{\"compatibilidade\":{\"minimo\":85.0,\"maximo\":100.0},"
                + "\"dificuldade\":{\"minimo\":60.0,\"maximo\":100.0}}}", criterios.toJson());
    }

    @Test
    void aListaDeCategoriasAceitaMaisDeUmItemParaFuturosModos() {
        CriteriosSelecao criterios = new CriteriosSelecao(CriteriosSelecao.VERSAO_ATUAL, ModoJogo.TRADICIONAL,
                MEDIO, 10, 5, List.of(1L, 4L, 7L), Map.of(MEDIO, 10),
                MEDIO.faixaCompatibilidade(), MEDIO.faixaDificuldade());

        assertEquals(true, criterios.toJson().contains("\"categoriaIds\":[1,4,7]"));
    }
}
