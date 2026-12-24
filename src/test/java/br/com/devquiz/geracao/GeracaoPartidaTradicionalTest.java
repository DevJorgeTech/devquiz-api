package br.com.devquiz.geracao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.support.ModosParaTeste;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GeracaoPartidaTradicionalTest {

    private SelecionadorDePerguntas selecionador;
    private GeracaoPartidaTradicional estrategia;

    private ModoPartida modoPartida;
    private Usuario usuario;
    private Categoria categoria;
    private NivelDificuldade nivelFacil;
    private NivelDificuldade nivelMedio;
    private NivelDificuldade nivelDificil;

    private static NivelDificuldade nivel(long id, String nome, String pontos) {
        NivelDificuldade nivel = new NivelDificuldade();
        nivel.setId(id);
        nivel.setNome(nome);
        nivel.setPontosAcerto(new BigDecimal(pontos));
        return nivel;
    }

    @BeforeEach
    void preparar() {
        selecionador = mock(SelecionadorDePerguntas.class);
        estrategia = new GeracaoPartidaTradicional(selecionador, new MontadorDePartida(new Random(7)),
                new PartidaProperties(5, 10, 30));

        modoPartida = ModosParaTeste.tradicional();
        usuario = new Usuario();
        categoria = new Categoria();
        categoria.setId(7L);
        categoria.setNome("Java");
        nivelFacil = nivel(1L, "Fácil", "10");
        nivelMedio = nivel(2L, "Médio", "20");
        nivelDificil = nivel(3L, "Difícil", "30");
        when(selecionador.carregarNiveisAtivos()).thenReturn(new NiveisAtivos(Map.of(
                NivelDificuldadeTipo.FACIL, nivelFacil,
                NivelDificuldadeTipo.MEDIO, nivelMedio,
                NivelDificuldadeTipo.DIFICIL, nivelDificil)));
        // devolve tantas perguntas novas quantas forem pedidas
        when(selecionador.selecionar(any(PedidoDePerguntas.class))).thenAnswer(invocacao -> {
            PedidoDePerguntas pedido = invocacao.getArgument(0);
            return java.util.stream.Stream.generate(PartidaPergunta::new).limit(pedido.quantidade()).toList();
        });
    }

    private ParametrosGeracaoTradicional parametros(NivelDificuldade nivelDaPartida, NivelDificuldadeTipo tipo, int quantidade) {
        return new ParametrosGeracaoTradicional(modoPartida, usuario, nivelDaPartida, tipo, quantidade, categoria);
    }

    private List<PedidoDePerguntas> pedidosFeitos(int vezes) {
        ArgumentCaptor<PedidoDePerguntas> captor = ArgumentCaptor.forClass(PedidoDePerguntas.class);
        verify(selecionador, times(vezes)).selecionar(captor.capture());
        return captor.getAllValues();
    }

    @Test
    void declaraOModoTradicional() {
        assertEquals(ModoJogo.TRADICIONAL, estrategia.modo());
    }

    @Test
    void partidaDificilPedeMediasEDificeisNaProporcao() {
        Partida partida = estrategia.gerar(parametros(nivelDificil, NivelDificuldadeTipo.DIFICIL, 10));

        List<PedidoDePerguntas> pedidos = pedidosFeitos(2);
        assertEquals(NivelDificuldadeTipo.MEDIO, pedidos.get(0).tipoPergunta());
        assertEquals(4, pedidos.get(0).quantidade());
        assertEquals(NivelDificuldadeTipo.DIFICIL, pedidos.get(1).tipoPergunta());
        assertEquals(6, pedidos.get(1).quantidade());
        assertEquals(10, partida.getPerguntas().size());
    }

    @Test
    void cadaPedidoLevaACategoriaOsNiveisDaPerguntaEDaPartida() {
        estrategia.gerar(parametros(nivelDificil, NivelDificuldadeTipo.DIFICIL, 2));

        for (PedidoDePerguntas pedido : pedidosFeitos(2)) {
            assertSame(categoria, pedido.categoria());
            assertEquals(NivelDificuldadeTipo.DIFICIL, pedido.tipoPartida());
        }
        // os niveis das perguntas sao as entidades ativas correspondentes
        List<PedidoDePerguntas> pedidos = pedidosFeitos(2);
        assertSame(nivelMedio, pedidos.get(0).nivelPergunta());
        assertSame(nivelDificil, pedidos.get(1).nivelPergunta());
    }

    @Test
    void partidaFacilFazUmUnicoPedidoDePerguntasFaceis() {
        Partida partida = estrategia.gerar(parametros(nivelFacil, NivelDificuldadeTipo.FACIL, 3));

        List<PedidoDePerguntas> pedidos = pedidosFeitos(1);
        assertEquals(NivelDificuldadeTipo.FACIL, pedidos.get(0).tipoPergunta());
        assertEquals(3, pedidos.get(0).quantidade());
        assertEquals(3, partida.getPerguntas().size());
    }

    @Test
    void naoFazPedidoParaNivelSemPerguntasNaDistribuicao() {
        // partida Dificil com 1 pergunta: 0 Media e 1 Dificil
        estrategia.gerar(parametros(nivelDificil, NivelDificuldadeTipo.DIFICIL, 1));

        List<PedidoDePerguntas> pedidos = pedidosFeitos(1);
        assertEquals(NivelDificuldadeTipo.DIFICIL, pedidos.get(0).tipoPergunta());
    }

    @Test
    void registraModoUsuarioNivelEOrdemDasPerguntas() {
        Partida partida = estrategia.gerar(parametros(nivelDificil, NivelDificuldadeTipo.DIFICIL, 2));

        assertSame(modoPartida, partida.getModoPartida());
        assertSame(usuario, partida.getUsuario());
        assertSame(nivelDificil, partida.getNivelDificuldade());
        assertEquals(List.of(1, 2), partida.getPerguntas().stream().map(PartidaPergunta::getOrdem).toList());
        partida.getPerguntas().forEach(p -> assertSame(partida, p.getPartida()));
    }

    @Test
    void gravaOsCriteriosAplicadosNaPartida() {
        Partida partida = estrategia.gerar(parametros(nivelDificil, NivelDificuldadeTipo.DIFICIL, 10));

        String json = partida.getCriteriosSelecao();
        assertTrue(json.contains("\"modo\":\"TRADICIONAL\""));
        assertTrue(json.contains("\"nivelPartida\":\"DIFICIL\""));
        assertTrue(json.contains("\"quantidade\":10"));
        assertTrue(json.contains("\"alternativasPorPergunta\":5"));
        assertTrue(json.contains("\"categoriaIds\":[7]"));
        assertTrue(json.contains("\"distribuicaoNiveis\":{\"MEDIO\":4,\"DIFICIL\":6}"));
        assertTrue(json.contains("\"compatibilidade\":{\"minimo\":85.0,\"maximo\":100.0}"));
    }

    @Test
    void propagaAFalhaDoSelecionadorSemCriarPartida() {
        when(selecionador.selecionar(any(PedidoDePerguntas.class)))
                .thenThrow(new RegraNegocioException("Não há perguntas suficientes na categoria Java"));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> estrategia.gerar(parametros(nivelFacil, NivelDificuldadeTipo.FACIL, 3)));

        assertTrue(erro.getMessage().contains("Não há perguntas suficientes"));
    }

    @Test
    void falhaQuandoUmNivelNecessarioNaoEstaAtivo() {
        when(selecionador.carregarNiveisAtivos()).thenReturn(new NiveisAtivos(Map.of(
                NivelDificuldadeTipo.FACIL, nivelFacil,
                NivelDificuldadeTipo.MEDIO, nivelMedio)));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> estrategia.gerar(parametros(nivelDificil, NivelDificuldadeTipo.DIFICIL, 2)));

        assertTrue(erro.getMessage().contains("Difícil"));
    }
}
