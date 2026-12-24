package br.com.devquiz.service;

import br.com.devquiz.dto.PartidaPerguntaResponse;
import br.com.devquiz.dto.ResultadoRespostaResponse;
import br.com.devquiz.entity.Alternativa;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.PartidaPerguntaAlternativa;
import br.com.devquiz.entity.RespostaPartida;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PartidaMapperTest {

    @Test
    void naoExpõeAlternativaCorretaAntesDaResposta() {
        PartidaPergunta pergunta = mock(PartidaPergunta.class);
        PartidaPerguntaAlternativa opcao = mock(PartidaPerguntaAlternativa.class);
        Alternativa alternativa = mock(Alternativa.class);
        when(pergunta.getId()).thenReturn(10L);
        when(pergunta.getOrdem()).thenReturn(1);
        when(pergunta.getDescricaoSnapshot()).thenReturn("Enunciado");
        when(pergunta.getNomeNivelSnapshot()).thenReturn("Médio");
        when(pergunta.getPontosSnapshot()).thenReturn(new BigDecimal("20.00"));
        when(pergunta.getAlternativasApresentadas()).thenReturn(List.of(opcao));
        when(opcao.getAlternativa()).thenReturn(alternativa);
        when(alternativa.getId()).thenReturn(123L);
        when(opcao.getOrdemExibicao()).thenReturn(1);
        when(opcao.getDescricaoSnapshot()).thenReturn("Opção apresentada");

        PartidaPerguntaResponse resposta = PartidaMapper.paraPergunta(pergunta, null);

        assertNull(resposta.resposta());
        assertEquals(123L, resposta.alternativas().getFirst().id());
        assertTrue(java.util.Arrays.stream(resposta.alternativas().getFirst().getClass().getRecordComponents())
                .noneMatch(componente -> componente.getName().toLowerCase().contains("correta")));
    }

    @Test
    void revelaAlternativaCorretaSomenteDepoisDaResposta() {
        PartidaPergunta pergunta = mock(PartidaPergunta.class);
        Alternativa correta = mock(Alternativa.class);
        Alternativa escolhida = mock(Alternativa.class);
        RespostaPartida respostaPartida = mock(RespostaPartida.class);
        when(pergunta.getId()).thenReturn(10L);
        when(pergunta.getOrdem()).thenReturn(1);
        when(pergunta.getDescricaoSnapshot()).thenReturn("Enunciado");
        when(pergunta.getNomeNivelSnapshot()).thenReturn("Médio");
        when(pergunta.getPontosSnapshot()).thenReturn(new BigDecimal("20.00"));
        when(pergunta.getAlternativasApresentadas()).thenReturn(List.of());
        when(pergunta.getAlternativaCorreta()).thenReturn(correta);
        when(correta.getId()).thenReturn(123L);
        when(respostaPartida.getAlternativa()).thenReturn(escolhida);
        when(escolhida.getId()).thenReturn(123L);
        when(respostaPartida.getCorreta()).thenReturn(true);
        when(respostaPartida.getPontosObtidos()).thenReturn(new BigDecimal("20.00"));
        when(respostaPartida.getDataResposta()).thenReturn(LocalDateTime.of(2026, 12, 4, 10, 0));

        PartidaPerguntaResponse resposta = PartidaMapper.paraPergunta(pergunta, respostaPartida);

        ResultadoRespostaResponse resultado = resposta.resposta();
        assertEquals(123L, resultado.alternativaCorretaId());
        assertEquals(true, resultado.correta());
    }
}
