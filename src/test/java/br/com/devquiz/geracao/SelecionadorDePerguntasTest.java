package br.com.devquiz.geracao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import br.com.devquiz.repository.PerguntaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SelecionadorDePerguntasTest {

    private static final long ID_MEDIO = 2L;
    private static final long ID_CATEGORIA = 7L;

    private NivelDificuldadeRepository nivelRepository;
    private PerguntaRepository perguntaRepository;
    private MontadorDePergunta montador;
    private SelecionadorDePerguntas selecionador;

    private Categoria categoria;
    private NivelDificuldade nivelMedio;

    @BeforeEach
    void preparar() {
        nivelRepository = mock(NivelDificuldadeRepository.class);
        perguntaRepository = mock(PerguntaRepository.class);
        montador = mock(MontadorDePergunta.class);
        selecionador = new SelecionadorDePerguntas(nivelRepository, perguntaRepository, montador,
                new PartidaProperties(5, 10, 30), new Random(7));

        categoria = new Categoria();
        categoria.setId(ID_CATEGORIA);
        categoria.setNome("Java");
        nivelMedio = new NivelDificuldade();
        nivelMedio.setId(ID_MEDIO);
        nivelMedio.setNome("Médio");
        nivelMedio.setPontosAcerto(new BigDecimal("20"));
    }

    private PedidoDePerguntas pedido(NivelDificuldadeTipo tipoPartida, int quantidade) {
        return new PedidoDePerguntas(categoria, nivelMedio, NivelDificuldadeTipo.MEDIO, tipoPartida, quantidade);
    }

    private List<Long> elegiveis() {
        return perguntaRepository.findIdsElegiveis(any(), any(), any(), eq(ID_MEDIO), eq(ID_CATEGORIA),
                any(), any(), any(), any(), anyLong());
    }

    @Test
    void carregaOsNiveisAtivosIndexadosPorTipo() {
        NivelDificuldade facil = new NivelDificuldade();
        facil.setNome("Fácil");
        when(nivelRepository.findByAtivoOrderByPontosAcertoAsc(Boolean.TRUE)).thenReturn(List.of(facil, nivelMedio));

        NiveisAtivos niveis = selecionador.carregarNiveisAtivos();

        assertSame(facil, niveis.exigir(NivelDificuldadeTipo.FACIL));
        assertSame(nivelMedio, niveis.exigir(NivelDificuldadeTipo.MEDIO));
    }

    @Test
    void consultaOsElegiveisComAsFaixasDoNivelDaPartidaEACategoria() {
        when(elegiveis()).thenReturn(List.of(10L));
        when(montador.montar(any(), any())).thenReturn(Optional.of(new PartidaPergunta()));

        selecionador.selecionar(pedido(NivelDificuldadeTipo.MEDIO, 1));

        // partida Media: compatibilidade 75-90, dificuldade 30-75, 4 distratores (5 alternativas)
        verify(perguntaRepository).findIdsElegiveis(eq(true), eq(true), eq(false), eq(ID_MEDIO), eq(ID_CATEGORIA),
                eq(BigDecimal.valueOf(75.0)), eq(BigDecimal.valueOf(90.0)),
                eq(BigDecimal.valueOf(30.0)), eq(BigDecimal.valueOf(75.0)), eq(4L));
    }

    @Test
    void usaOsCriteriosDoNivelDaPartidaENaoDoNivelDaPergunta() {
        when(elegiveis()).thenReturn(List.of(10L));
        when(montador.montar(any(), any())).thenReturn(Optional.of(new PartidaPergunta()));

        // pergunta Media em partida Dificil: faixas da partida Dificil (85-100 e 60-100)
        selecionador.selecionar(pedido(NivelDificuldadeTipo.DIFICIL, 1));

        verify(perguntaRepository).findIdsElegiveis(any(), any(), any(), eq(ID_MEDIO), eq(ID_CATEGORIA),
                eq(BigDecimal.valueOf(85.0)), eq(BigDecimal.valueOf(100.0)),
                eq(BigDecimal.valueOf(60.0)), eq(BigDecimal.valueOf(100.0)), anyLong());
        verify(montador).montar(eq(10L), eq(NivelDificuldadeTipo.DIFICIL));
    }

    @Test
    void entregaExatamenteAQuantidadePedidaSemRepeticao() {
        when(elegiveis()).thenReturn(List.of(1L, 2L, 3L, 4L, 5L));
        when(montador.montar(any(), any())).thenAnswer(invocacao -> Optional.of(new PartidaPergunta()));

        List<PartidaPergunta> perguntas = selecionador.selecionar(pedido(NivelDificuldadeTipo.MEDIO, 3));

        assertEquals(3, perguntas.size());
        assertEquals(3, perguntas.stream().distinct().count());
    }

    @Test
    void falhaCedoSemMontarNadaQuandoHaMenosElegiveisQueOsNecessarios() {
        when(elegiveis()).thenReturn(List.of(1L, 2L));

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> selecionador.selecionar(pedido(NivelDificuldadeTipo.MEDIO, 3)));

        assertTrue(erro.getMessage().contains("Não há perguntas suficientes"));
        assertTrue(erro.getMessage().contains("necessárias: 3, disponíveis: 2"));
        verify(montador, never()).montar(any(), any());
    }

    @Test
    void amensagemDeFaltaInformaACategoriaOsNiveisEAsQuantidades() {
        when(elegiveis()).thenReturn(List.of());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> selecionador.selecionar(pedido(NivelDificuldadeTipo.DIFICIL, 2)));

        assertTrue(erro.getMessage().contains("categoria Java"));
        assertTrue(erro.getMessage().contains("nível Médio"));
        assertTrue(erro.getMessage().contains("partida Difícil"));
        assertTrue(erro.getMessage().contains("necessárias: 2, disponíveis: 0"));
    }

    @Test
    void naoEntregaPartidaIncompletaSeUmaPerguntaDeixarDeSerValidaDuranteAMontagem() {
        when(elegiveis()).thenReturn(List.of(1L, 2L));
        when(montador.montar(eq(1L), any())).thenReturn(Optional.of(new PartidaPergunta()));
        when(montador.montar(eq(2L), any())).thenReturn(Optional.empty());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> selecionador.selecionar(pedido(NivelDificuldadeTipo.MEDIO, 2)));

        assertTrue(erro.getMessage().contains("necessárias: 2, disponíveis: 1"));
    }

    @Test
    void usaAsDemaisElegiveisQuandoUmaFalhaNaMontagem() {
        when(elegiveis()).thenReturn(List.of(1L, 2L));
        when(montador.montar(eq(1L), any())).thenReturn(Optional.empty());
        when(montador.montar(eq(2L), any())).thenReturn(Optional.of(new PartidaPergunta()));

        // quantidade 1 com 2 elegiveis: se o sorteio comecar pela invalida, usa a outra
        List<PartidaPergunta> perguntas = selecionador.selecionar(pedido(NivelDificuldadeTipo.MEDIO, 1));

        assertEquals(1, perguntas.size());
    }
}
