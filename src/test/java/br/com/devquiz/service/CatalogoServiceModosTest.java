package br.com.devquiz.service;

import br.com.devquiz.dto.ModoJogoResponse;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.geracao.EstrategiaGeracaoFactory;
import br.com.devquiz.geracao.EstrategiaGeracaoPartida;
import br.com.devquiz.geracao.ParametrosGeracao;
import br.com.devquiz.validacao.EstrategiaValidacaoFactory;
import br.com.devquiz.validacao.EstrategiaValidacaoParametrosPartida;
import br.com.devquiz.repository.CategoriaRepository;
import br.com.devquiz.repository.ModoPartidaRepository;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import br.com.devquiz.support.ModosParaTeste;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Regras do catalogo de modos (sem cache; o cache e testado em CatalogoServiceCacheTest). */
class CatalogoServiceModosTest {

    private static final EstrategiaGeracaoPartida ESTRATEGIA_TRADICIONAL = new EstrategiaGeracaoPartida() {
        @Override
        public ModoJogo modo() {
            return ModoJogo.TRADICIONAL;
        }

        @Override
        public Partida gerar(ParametrosGeracao parametros) {
            return new Partida();
        }
    };

    private final ModoPartidaRepository modoRepository = mock(ModoPartidaRepository.class);

    private CatalogoService servico(List<EstrategiaGeracaoPartida> estrategias) {
        EstrategiaValidacaoParametrosPartida validacao = mock(EstrategiaValidacaoParametrosPartida.class);
        when(validacao.modo()).thenReturn(ModoJogo.TRADICIONAL);
        return servico(estrategias, List.of(validacao));
    }

    private CatalogoService servico(List<EstrategiaGeracaoPartida> geracao,
                                    List<EstrategiaValidacaoParametrosPartida> validacao) {
        return new CatalogoService(mock(CategoriaRepository.class), mock(NivelDificuldadeRepository.class),
                modoRepository, new EstrategiaGeracaoFactory(geracao),
                new EstrategiaValidacaoFactory(validacao));
    }

    @Test
    void listaOsModosAtivosComEstrategiasDeValidacaoEGeracao() {
        when(modoRepository.findByAtivoOrderByIdAsc(Boolean.TRUE))
                .thenReturn(List.of(ModosParaTeste.tradicional()));

        List<ModoJogoResponse> modos = servico(List.of(ESTRATEGIA_TRADICIONAL)).listarModosJogo();

        assertEquals(1, modos.size());
        assertEquals("TRADICIONAL", modos.get(0).codigo());
        assertEquals("Tradicional", modos.get(0).nome());
    }

    @Test
    void ignoraModoCadastradoQueAAplicacaoAindaNaoConhece() {
        when(modoRepository.findByAtivoOrderByIdAsc(Boolean.TRUE)).thenReturn(List.of(
                ModosParaTeste.tradicional(), ModosParaTeste.modo("PERSONALIZADA", "Personalizada", true)));

        List<ModoJogoResponse> modos = servico(List.of(ESTRATEGIA_TRADICIONAL)).listarModosJogo();

        assertEquals(List.of("TRADICIONAL"), modos.stream().map(ModoJogoResponse::codigo).toList());
    }

    @Test
    void ignoraModoSemEstrategiaDeValidacaoRegistrada() {
        when(modoRepository.findByAtivoOrderByIdAsc(Boolean.TRUE)).thenReturn(List.of(ModosParaTeste.tradicional()));

        assertTrue(servico(List.of(ESTRATEGIA_TRADICIONAL), List.of()).listarModosJogo().isEmpty());
    }

    @Test
    void ignoraModoSemEstrategiaDeGeracaoRegistrada() {
        when(modoRepository.findByAtivoOrderByIdAsc(Boolean.TRUE)).thenReturn(List.of(ModosParaTeste.tradicional()));

        assertTrue(servico(List.of()).listarModosJogo().isEmpty());
    }
}
