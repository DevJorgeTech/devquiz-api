package br.com.devquiz.geracao;

import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.support.ModosParaTeste;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MontadorDePartidaTest {

    private final MontadorDePartida montador = new MontadorDePartida(new Random(3));

    private final ModoPartida modoPartida = ModosParaTeste.tradicional();
    private final Usuario usuario = new Usuario();
    private final NivelDificuldade nivel = new NivelDificuldade();
    private final ParametrosGeracao parametros = new ParametrosGeracaoTradicional(modoPartida, usuario, nivel,
            NivelDificuldadeTipo.MEDIO, 20, new Categoria());
    private final CriteriosSelecao criterios = new CriteriosSelecao(CriteriosSelecao.VERSAO_ATUAL,
            ModoJogo.TRADICIONAL, NivelDificuldadeTipo.MEDIO, 20, 5, List.of(1L),
            Map.of(NivelDificuldadeTipo.MEDIO, 20),
            NivelDificuldadeTipo.MEDIO.faixaCompatibilidade(), NivelDificuldadeTipo.MEDIO.faixaDificuldade());

    @Test
    void numeraDe1AteNELigaAsPerguntasAPartidaERegistraModoECriterios() {
        List<PartidaPergunta> perguntas = new ArrayList<>(IntStream.range(0, 20).mapToObj(i -> new PartidaPergunta()).toList());

        Partida partida = montador.montar(parametros, perguntas, criterios);

        assertSame(modoPartida, partida.getModoPartida());
        assertSame(usuario, partida.getUsuario());
        assertSame(nivel, partida.getNivelDificuldade());
        assertEquals(criterios.toJson(), partida.getCriteriosSelecao());
        assertEquals(IntStream.rangeClosed(1, 20).boxed().toList(),
                partida.getPerguntas().stream().map(PartidaPergunta::getOrdem).toList());
        partida.getPerguntas().forEach(p -> assertSame(partida, p.getPartida()));
    }

    @Test
    void misturaAsPerguntasSemPerderNenhuma() {
        List<PartidaPergunta> perguntas = new ArrayList<>(IntStream.range(0, 20).mapToObj(i -> new PartidaPergunta()).toList());

        Partida partida = montador.montar(parametros, perguntas, criterios);

        assertEquals(20, partida.getPerguntas().stream().distinct().count());
        assertTrue(partida.getPerguntas().containsAll(perguntas));
        // com 20 perguntas, a ordem original nao deve ser mantida
        assertTrue(!partida.getPerguntas().equals(perguntas));
    }

    @Test
    void naoAlteraAListaRecebida() {
        List<PartidaPergunta> perguntas = new ArrayList<>(IntStream.range(0, 5).mapToObj(i -> new PartidaPergunta()).toList());
        List<PartidaPergunta> copia = List.copyOf(perguntas);

        montador.montar(parametros, perguntas, criterios);

        assertEquals(copia, perguntas);
    }
}
