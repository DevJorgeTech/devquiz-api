package br.com.devquiz.geracao;

import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.support.ModosParaTeste;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class GeradorDePartidaTest {

    @Test
    void delegaAGeracaoParaAEstrategiaDoModo() {
        Partida esperada = new Partida();
        ParametrosGeracao[] recebido = new ParametrosGeracao[1];

        EstrategiaGeracaoPartida estrategia = new EstrategiaGeracaoPartida() {
            @Override
            public ModoJogo modo() {
                return ModoJogo.TRADICIONAL;
            }

            @Override
            public Partida gerar(ParametrosGeracao parametros) {
                recebido[0] = parametros;
                return esperada;
            }
        };
        GeradorDePartida gerador = new GeradorDePartida(new EstrategiaGeracaoFactory(List.of(estrategia)));

        ParametrosGeracao parametros = new ParametrosGeracaoTradicional(ModosParaTeste.tradicional(), new Usuario(), new NivelDificuldade(),
                NivelDificuldadeTipo.FACIL, 5, new Categoria());

        assertSame(esperada, gerador.gerar(parametros));
        assertEquals(parametros, recebido[0]);
    }
}
