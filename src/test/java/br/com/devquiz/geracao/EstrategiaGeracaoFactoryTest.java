package br.com.devquiz.geracao;

import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.enums.ModoJogo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EstrategiaGeracaoFactoryTest {

    /** Estrategia de teste para o modo tradicional. */
    private static final class EstrategiaFalsa implements EstrategiaGeracaoPartida {
        @Override
        public ModoJogo modo() {
            return ModoJogo.TRADICIONAL;
        }

        @Override
        public Partida gerar(ParametrosGeracao parametros) {
            return new Partida();
        }
    }

    @Test
    void entregaAEstrategiaRegistradaParaOModo() {
        EstrategiaFalsa estrategia = new EstrategiaFalsa();
        EstrategiaGeracaoFactory factory = new EstrategiaGeracaoFactory(List.of(estrategia));

        assertSame(estrategia, factory.obter(ModoJogo.TRADICIONAL));
    }

    @Test
    void informaSeHaEstrategiaParaOModo() {
        assertTrue(new EstrategiaGeracaoFactory(List.of(new EstrategiaFalsa())).suporta(ModoJogo.TRADICIONAL));
        assertFalse(new EstrategiaGeracaoFactory(List.of()).suporta(ModoJogo.TRADICIONAL));
    }

    @Test
    void falhaNaInicializacaoQuandoDuasEstrategiasDeclaramOMesmoModo() {
        IllegalStateException erro = assertThrows(IllegalStateException.class,
                () -> new EstrategiaGeracaoFactory(List.of(new EstrategiaFalsa(), new EstrategiaFalsa())));

        assertTrue(erro.getMessage().contains("TRADICIONAL"));
    }

    @Test
    void falhaQuandoNaoHaEstrategiaParaOModo() {
        EstrategiaGeracaoFactory factory = new EstrategiaGeracaoFactory(List.of());

        assertThrows(IllegalStateException.class, () -> factory.obter(ModoJogo.TRADICIONAL));
    }
}
