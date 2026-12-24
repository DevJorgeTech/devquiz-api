package br.com.devquiz.entity.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NivelDificuldadeTipoTest {

    @Test
    void resolveNomesComAcentuacaoDoBanco() {
        assertEquals(NivelDificuldadeTipo.FACIL, NivelDificuldadeTipo.deNomeExibicao("Fácil"));
        assertEquals(NivelDificuldadeTipo.MEDIO, NivelDificuldadeTipo.deNomeExibicao("Médio"));
        assertEquals(NivelDificuldadeTipo.DIFICIL, NivelDificuldadeTipo.deNomeExibicao("Difícil"));
    }

    @Test
    void ignoraCaixaEAcentos() {
        assertEquals(NivelDificuldadeTipo.DIFICIL, NivelDificuldadeTipo.deNomeExibicao(" DIFICIL "));
        assertEquals(NivelDificuldadeTipo.MEDIO, NivelDificuldadeTipo.deNomeExibicao("medio"));
    }

    @Test
    void rejeitaNomeDesconhecido() {
        assertThrows(IllegalArgumentException.class, () -> NivelDificuldadeTipo.deNomeExibicao("Extremo"));
        assertThrows(IllegalArgumentException.class, () -> NivelDificuldadeTipo.deNomeExibicao(null));
    }

    @Test
    void nomeDeExibicaoTemAcentuacao() {
        assertEquals("Fácil", NivelDificuldadeTipo.FACIL.getNomeExibicao());
    }
}
