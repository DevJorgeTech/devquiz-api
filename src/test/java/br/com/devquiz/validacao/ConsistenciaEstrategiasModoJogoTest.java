package br.com.devquiz.validacao;

import br.com.devquiz.geracao.EstrategiaGeracaoFactory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConsistenciaEstrategiasModoJogoTest {

    @Test
    void aceitaModoComEstrategiasDeValidacaoEGeracao() {
        var validacao = new EstrategiaValidacaoFactory(List.of(new EstrategiaValidacaoTradicional(
                new br.com.devquiz.config.PartidaProperties(5, 10, 30),
                org.mockito.Mockito.mock(br.com.devquiz.repository.CategoriaRepository.class))));
        var geracao = new EstrategiaGeracaoFactory(List.of(new br.com.devquiz.geracao.GeracaoPartidaTradicional(
                org.mockito.Mockito.mock(br.com.devquiz.geracao.SelecionadorDePerguntas.class),
                org.mockito.Mockito.mock(br.com.devquiz.geracao.MontadorDePartida.class),
                new br.com.devquiz.config.PartidaProperties(5, 10, 30))));

        assertDoesNotThrow(() -> new ConsistenciaEstrategiasModoJogo(validacao, geracao));
    }

    @Test
    void falhaQuandoModoNaoPossuiEstrategiaDeValidacao() {
        var validacao = new EstrategiaValidacaoFactory(List.of());
        var geracao = new EstrategiaGeracaoFactory(List.of(
                new br.com.devquiz.geracao.GeracaoPartidaTradicional(
                        org.mockito.Mockito.mock(br.com.devquiz.geracao.SelecionadorDePerguntas.class),
                        org.mockito.Mockito.mock(br.com.devquiz.geracao.MontadorDePartida.class),
                        new br.com.devquiz.config.PartidaProperties(5, 10, 30))));

        assertThrows(IllegalStateException.class,
                () -> new ConsistenciaEstrategiasModoJogo(validacao, geracao));
    }

    @Test
    void falhaQuandoModoNaoPossuiEstrategiaDeGeracao() {
        EstrategiaValidacaoParametrosPartida estrategia = org.mockito.Mockito.mock(
                EstrategiaValidacaoParametrosPartida.class);
        org.mockito.Mockito.when(estrategia.modo()).thenReturn(br.com.devquiz.entity.enums.ModoJogo.TRADICIONAL);
        var validacao = new EstrategiaValidacaoFactory(List.of(estrategia));
        var geracao = new EstrategiaGeracaoFactory(List.of());

        assertThrows(IllegalStateException.class,
                () -> new ConsistenciaEstrategiasModoJogo(validacao, geracao));
    }
}
