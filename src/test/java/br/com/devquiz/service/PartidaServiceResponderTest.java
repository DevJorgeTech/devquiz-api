package br.com.devquiz.service;

import br.com.devquiz.dto.ResponderRequest;
import br.com.devquiz.entity.*;
import br.com.devquiz.entity.enums.StatusPartida;
import br.com.devquiz.exception.ConflitoException;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.exception.RegraNegocioException;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartidaServiceResponderTest {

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
    private PartidaPergunta pergunta;
    private Alternativa correta;
    private Alternativa incorreta;

    @BeforeEach
    void setUp() {
        partida = new Partida();
        partida.setId(10L);
        partida.setStatus(StatusPartida.EM_ANDAMENTO);
        partida.setPontuacaoTotal(new BigDecimal("5.00"));

        correta = new Alternativa();
        correta.setId(100L);
        incorreta = new Alternativa();
        incorreta.setId(101L);

        pergunta = new PartidaPergunta();
        pergunta.setId(20L);
        pergunta.setPartida(partida);
        pergunta.setAlternativaCorreta(correta);
        pergunta.setPontosSnapshot(new BigDecimal("20.00"));
    }

    private void prepararOpcao(Long alternativaId, Alternativa alternativa) {
        PartidaPerguntaAlternativa opcao = new PartidaPerguntaAlternativa();
        opcao.setId(new PartidaPerguntaAlternativaId(20L, alternativaId));
        opcao.setAlternativa(alternativa);
        when(opcaoRepository.findById(new PartidaPerguntaAlternativaId(20L, alternativaId)))
                .thenReturn(Optional.of(opcao));
    }

    private void prepararFluxo() {
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));
        when(perguntaRepository.findByIdAndPartidaId(20L, 10L)).thenReturn(Optional.of(pergunta));
        when(respostaRepository.existsByPartidaPerguntaId(20L)).thenReturn(false);
    }

    private void prepararContagem(Long total, Long respondidas) {
        when(perguntaRepository.countByPartidaId(10L)).thenReturn(total);
        when(respostaRepository.countByPartidaId(10L)).thenReturn(respondidas);
    }

    @Test
    void respostaCorretaRegistraPontosESomaPontuacao() {
        prepararFluxo();
        prepararContagem(2L, 1L);
        prepararOpcao(100L, correta);

        var response = service.responder(10L, 20L, new ResponderRequest(100L));

        assertTrue(response.resultado().correta());
        assertEquals(new BigDecimal("20.00"), response.resultado().pontosObtidos());
        assertEquals(new BigDecimal("25.00"), response.pontuacaoTotal());
        assertFalse(response.partidaFinalizada());
        assertEquals(StatusPartida.EM_ANDAMENTO, partida.getStatus());
        verify(respostaRepository).save(argThat(r -> Boolean.TRUE.equals(r.getCorreta())
                && new BigDecimal("20.00").compareTo(r.getPontosObtidos()) == 0));
    }

    @Test
    void respostaIncorretaNaoConcedePontos() {
        prepararFluxo();
        prepararContagem(2L, 1L);
        prepararOpcao(101L, incorreta);

        var response = service.responder(10L, 20L, new ResponderRequest(101L));

        assertFalse(response.resultado().correta());
        assertEquals(BigDecimal.ZERO, response.resultado().pontosObtidos());
        assertEquals(new BigDecimal("5.00"), response.pontuacaoTotal());
    }

    @Test
    void ultimaRespostaFinalizaPartidaAutomaticamente() {
        prepararFluxo();
        prepararContagem(1L, 1L);
        prepararOpcao(100L, correta);

        var response = service.responder(10L, 20L, new ResponderRequest(100L));

        assertTrue(response.partidaFinalizada());
        assertEquals(StatusPartida.FINALIZADA, response.statusPartida());
        assertNotNull(partida.getDataFim());
    }

    @Test
    void respostaRepetidaEhRejeitadaSemPersistir() {
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));
        when(perguntaRepository.findByIdAndPartidaId(20L, 10L)).thenReturn(Optional.of(pergunta));
        when(respostaRepository.existsByPartidaPerguntaId(20L)).thenReturn(true);

        assertThrows(ConflitoException.class,
                () -> service.responder(10L, 20L, new ResponderRequest(100L)));
        verify(respostaRepository, never()).save(any());
    }

    @Test
    void partidaEncerradaNaoAceitaResposta() {
        partida.setStatus(StatusPartida.FINALIZADA);
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));

        assertThrows(ConflitoException.class,
                () -> service.responder(10L, 20L, new ResponderRequest(100L)));
        verify(perguntaRepository, never()).findByIdAndPartidaId(any(), any());
    }

    @Test
    void partidaInexistenteEhRejeitada() {
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.responder(10L, 20L, new ResponderRequest(100L)));
    }

    @Test
    void perguntaQueNaoPertenceAPartidaEhRejeitada() {
        when(partidaRepository.findParaAtualizacaoById(10L)).thenReturn(Optional.of(partida));
        when(perguntaRepository.findByIdAndPartidaId(20L, 10L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.responder(10L, 20L, new ResponderRequest(100L)));
    }

    @Test
    void alternativaForaDasOpcoesApresentadasEhRejeitada() {
        prepararFluxo();
        when(opcaoRepository.findById(new PartidaPerguntaAlternativaId(20L, 999L)))
                .thenReturn(Optional.empty());
        assertThrows(RegraNegocioException.class,
                () -> service.responder(10L, 20L, new ResponderRequest(999L)));
        verify(respostaRepository, never()).save(any());
    }
}
