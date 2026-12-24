package br.com.devquiz.service;

import br.com.devquiz.entity.*;
import br.com.devquiz.entity.enums.StatusPartida;
import br.com.devquiz.exception.ConflitoException;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.geracao.GeradorDePartida;
import br.com.devquiz.repository.*;
import br.com.devquiz.validacao.EstrategiaValidacaoFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartidaServiceFinalizarDetalharTest {
    @Mock GeradorDePartida gerador;
    @Mock EstrategiaValidacaoFactory validacaoFactory;
    @Mock UsuarioRepository usuarioRepository;
    @Mock NivelDificuldadeRepository nivelRepository;
    @Mock ModoPartidaRepository modoRepository;
    @Mock PartidaRepository partidaRepository;
    @Mock PartidaPerguntaRepository perguntaRepository;
    @Mock PartidaPerguntaAlternativaRepository opcaoRepository;
    @Mock RespostaPartidaRepository respostaRepository;
    @InjectMocks PartidaService service;

    private Partida partida;

    @BeforeEach
    void setUp() {
        partida = new Partida();
        partida.setId(10L);
        partida.setStatus(StatusPartida.EM_ANDAMENTO);
        partida.setPontuacaoTotal(new BigDecimal("30.00"));
        partida.setDataInicio(java.time.LocalDateTime.now().minusMinutes(2));
        NivelDificuldade nivel = new NivelDificuldade();
        nivel.setId(2L);
        nivel.setNome("Médio");
        nivel.setPontosAcerto(new BigDecimal("20.00"));
        partida.setNivelDificuldade(nivel);
        ModoPartida modo = new ModoPartida();
        modo.setCodigo("TRADICIONAL");
        partida.setModoPartida(modo);
    }

    private void prepararDetalhamento() {
        when(partidaRepository.findComNivelById(10L)).thenReturn(Optional.of(partida));
        when(perguntaRepository.findDetalhadasByPartidaId(10L)).thenReturn(List.of());
        when(respostaRepository.findByPartidaId(10L)).thenReturn(List.of());
    }

    @Test
    void finalizarPartidaEmAndamentoDefineStatusEDataFim() {
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));
        prepararDetalhamento();

        var response = service.finalizar(10L);

        assertEquals(StatusPartida.FINALIZADA, partida.getStatus());
        assertNotNull(partida.getDataFim());
        assertEquals(StatusPartida.FINALIZADA, response.status());
    }

    @Test
    void finalizarPartidaJaFinalizadaEhIdempotente() {
        partida.setStatus(StatusPartida.FINALIZADA);
        var dataFim = java.time.LocalDateTime.now().minusMinutes(1);
        partida.setDataFim(dataFim);
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));
        prepararDetalhamento();

        service.finalizar(10L);

        assertEquals(dataFim, partida.getDataFim());
    }

    @Test
    void partidaCanceladaNaoPodeSerFinalizada() {
        partida.setStatus(StatusPartida.CANCELADA);
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));
        assertThrows(ConflitoException.class, () -> service.finalizar(10L));
        verify(partidaRepository, never()).findComNivelById(any());
    }

    @Test
    void finalizarPartidaInexistenteRetornaNaoEncontrado() {
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.finalizar(10L));
    }

    @Test
    void detalharRetornaEstadoEListaDePerguntas() {
        prepararDetalhamento();
        var response = service.detalhar(10L);
        assertEquals(10L, response.id());
        assertEquals("TRADICIONAL", response.modo());
        assertEquals(StatusPartida.EM_ANDAMENTO, response.status());
        assertEquals(0, response.totalPerguntas());
    }

    @Test
    void detalharPartidaInexistenteRetornaNaoEncontrado() {
        when(partidaRepository.findComNivelById(10L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service.detalhar(10L));
        verifyNoInteractions(perguntaRepository, respostaRepository);
    }
}
