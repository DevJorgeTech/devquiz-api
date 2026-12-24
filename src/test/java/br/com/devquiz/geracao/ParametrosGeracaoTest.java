package br.com.devquiz.geracao;

import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.support.ModosParaTeste;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParametrosGeracaoTest {

    @Test
    void parametrosTradicionaisDeclaramOModoTradicional() {
        ModoPartida modoPartida = ModosParaTeste.tradicional();

        ParametrosGeracao parametros = new ParametrosGeracaoTradicional(modoPartida, new Usuario(),
                new NivelDificuldade(), NivelDificuldadeTipo.MEDIO, 10, new Categoria());

        assertEquals(ModoJogo.TRADICIONAL, parametros.modo());
        assertSame(modoPartida, parametros.modoPartida());
        assertEquals(10, parametros.quantidade());
        assertEquals(NivelDificuldadeTipo.MEDIO, parametros.tipo());
    }

    @Test
    void todaPartidaTradicionalExigeUmaCategoria() {
        assertThrows(NullPointerException.class, () -> new ParametrosGeracaoTradicional(
                ModosParaTeste.tradicional(), new Usuario(), new NivelDificuldade(),
                NivelDificuldadeTipo.FACIL, 5, null));
    }

    @Test
    void exigeOModoCadastrado() {
        assertThrows(NullPointerException.class, () -> new ParametrosGeracaoTradicional(
                null, new Usuario(), new NivelDificuldade(), NivelDificuldadeTipo.FACIL, 5, new Categoria()));
    }

    @Test
    void rejeitaRegistroDeModoQueNaoSejaOTradicional() {
        ModoPartida outro = ModosParaTeste.modo("OUTRO", "Outro", true);

        assertThrows(IllegalArgumentException.class, () -> new ParametrosGeracaoTradicional(
                outro, new Usuario(), new NivelDificuldade(), NivelDificuldadeTipo.FACIL, 5, new Categoria()));
    }
}
