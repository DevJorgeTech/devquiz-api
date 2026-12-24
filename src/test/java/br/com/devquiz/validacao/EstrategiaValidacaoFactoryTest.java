package br.com.devquiz.validacao;

import br.com.devquiz.entity.enums.ModoJogo;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class EstrategiaValidacaoFactoryTest {

    @Test
    void registraERecuperaEstrategiaPeloModo() {
        EstrategiaValidacaoParametrosPartida tradicional = mock(EstrategiaValidacaoParametrosPartida.class);
        when(tradicional.modo()).thenReturn(ModoJogo.TRADICIONAL);

        EstrategiaValidacaoFactory factory = new EstrategiaValidacaoFactory(List.of(tradicional));

        assertTrue(factory.suporta(ModoJogo.TRADICIONAL));
        assertSame(tradicional, factory.obter(ModoJogo.TRADICIONAL));
    }

    @Test
    void rejeitaDuasEstrategiasParaOMesmoModo() {
        EstrategiaValidacaoParametrosPartida primeira = mock(EstrategiaValidacaoParametrosPartida.class);
        EstrategiaValidacaoParametrosPartida segunda = mock(EstrategiaValidacaoParametrosPartida.class);
        when(primeira.modo()).thenReturn(ModoJogo.TRADICIONAL);
        when(segunda.modo()).thenReturn(ModoJogo.TRADICIONAL);

        assertThrows(IllegalStateException.class,
                () -> new EstrategiaValidacaoFactory(List.of(primeira, segunda)));
    }
}
