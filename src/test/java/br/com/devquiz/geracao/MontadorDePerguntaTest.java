package br.com.devquiz.geracao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.entity.*;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.repository.PerguntaAlternativaRepository;
import br.com.devquiz.repository.PerguntaRepository;
import br.com.devquiz.selecao.CandidatoAlternativa;
import br.com.devquiz.selecao.SelecaoDistratores;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MontadorDePerguntaTest {
    @Mock SelecaoDistratores selecaoDistratores;
    @Mock PerguntaRepository perguntaRepository;
    @Mock PerguntaAlternativaRepository associacaoRepository;
    @Mock RandomGenerator random;

    private MontadorDePergunta montador;
    private Pergunta pergunta;
    private List<PerguntaAlternativa> associacoes;

    @BeforeEach
    void setUp() {
        montador = new MontadorDePergunta(new PartidaProperties(5, 10, 30), random,
                selecaoDistratores, perguntaRepository, associacaoRepository);
        NivelDificuldade nivel = new NivelDificuldade();
        nivel.setNome("Médio");
        nivel.setPontosAcerto(new BigDecimal("20.00"));
        pergunta = new Pergunta();
        pergunta.setId(1L);
        pergunta.setDescricao("O que é Java?");
        pergunta.setNivelDificuldade(nivel);

        associacoes = new ArrayList<>();
        for (long id = 1; id <= 5; id++) {
            Alternativa alternativa = new Alternativa();
            alternativa.setId(id);
            alternativa.setDescricao("Alternativa " + id);
            PerguntaAlternativa associacao = new PerguntaAlternativa();
            associacao.setAlternativa(alternativa);
            associacao.setCorreta(id == 1L);
            associacao.setCompatibilidade(new BigDecimal("80.00"));
            associacao.setDificuldade(new BigDecimal("50.00"));
            associacoes.add(associacao);
        }
    }

    @Test
    void montaPerguntaComUmaCorretaQuatroDistratoresESnapshots() {
        when(perguntaRepository.findComNivelById(1L)).thenReturn(Optional.of(pergunta));
        when(associacaoRepository.findByPerguntaIdAndAlternativaAtiva(1L, true)).thenReturn(associacoes);
        when(selecaoDistratores.selecionar(anyList(), eq(NivelDificuldadeTipo.MEDIO), eq(4)))
                .thenAnswer(invocation -> {
                    List<CandidatoAlternativa> candidatos = invocation.getArgument(0);
                    return Optional.of(candidatos.stream().limit(4).toList());
                });
        when(random.nextInt(anyInt())).thenReturn(0);

        PartidaPergunta resultado = montador.montar(1L, NivelDificuldadeTipo.MEDIO).orElseThrow();

        assertEquals("O que é Java?", resultado.getDescricaoSnapshot());
        assertEquals("Médio", resultado.getNomeNivelSnapshot());
        assertEquals(new BigDecimal("20.00"), resultado.getPontosSnapshot());
        assertEquals(5, resultado.getAlternativasApresentadas().size());
        assertEquals(1L, resultado.getAlternativasApresentadas().stream()
                .filter(a -> Boolean.TRUE.equals(a.getCorretaSnapshot())).count());
        assertEquals(1L, resultado.getAlternativaCorreta().getId());
        assertTrue(resultado.getAlternativasApresentadas().stream()
                .allMatch(a -> a.getDescricaoSnapshot() != null && a.getOrdemExibicao() >= 1));
    }

    @Test
    void perguntaInexistenteRetornaVazioSemConsultarAlternativas() {
        when(perguntaRepository.findComNivelById(99L)).thenReturn(Optional.empty());
        assertTrue(montador.montar(99L, NivelDificuldadeTipo.MEDIO).isEmpty());
        verifyNoInteractions(associacaoRepository, selecaoDistratores);
    }

    @Test
    void ausenciaDeAlternativaCorretaTornaPerguntaInelegivel() {
        when(perguntaRepository.findComNivelById(1L)).thenReturn(Optional.of(pergunta));
        List<PerguntaAlternativa> semCorreta = associacoes.stream().peek(a -> a.setCorreta(false)).toList();
        when(associacaoRepository.findByPerguntaIdAndAlternativaAtiva(1L, true)).thenReturn(semCorreta);
        assertTrue(montador.montar(1L, NivelDificuldadeTipo.MEDIO).isEmpty());
        verifyNoInteractions(selecaoDistratores);
    }

    @Test
    void distratoresInsuficientesTornamPerguntaInelegivel() {
        when(perguntaRepository.findComNivelById(1L)).thenReturn(Optional.of(pergunta));
        when(associacaoRepository.findByPerguntaIdAndAlternativaAtiva(1L, true)).thenReturn(associacoes);
        when(selecaoDistratores.selecionar(anyList(), eq(NivelDificuldadeTipo.MEDIO), eq(4)))
                .thenReturn(Optional.empty());
        assertTrue(montador.montar(1L, NivelDificuldadeTipo.MEDIO).isEmpty());
    }
}
