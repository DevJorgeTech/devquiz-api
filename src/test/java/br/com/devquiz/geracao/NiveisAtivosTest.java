package br.com.devquiz.geracao;

import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NiveisAtivosTest {

    @Test
    void entregaONivelAtivoDoTipo() {
        NivelDificuldade medio = new NivelDificuldade();
        NiveisAtivos niveis = new NiveisAtivos(Map.of(NivelDificuldadeTipo.MEDIO, medio));

        assertSame(medio, niveis.exigir(NivelDificuldadeTipo.MEDIO));
    }

    @Test
    void falhaClaramenteQuandoONivelNaoEstaAtivo() {
        NiveisAtivos niveis = new NiveisAtivos(Map.of());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> niveis.exigir(NivelDificuldadeTipo.DIFICIL));

        assertTrue(erro.getMessage().contains("Difícil"));
    }
}
