package br.com.devquiz.support;

import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.enums.ModoJogo;

/** Fabrica de registros de MODO_PARTIDA para os testes. */
public final class ModosParaTeste {

    private ModosParaTeste() {
    }

    /** Registro ativo do modo TRADICIONAL. */
    public static ModoPartida tradicional() {
        return modo(ModoJogo.TRADICIONAL.name(), "Tradicional", true);
    }

    public static ModoPartida modo(String codigo, String nome, boolean ativo) {
        ModoPartida modo = new ModoPartida();
        modo.setCodigo(codigo);
        modo.setNome(nome);
        modo.setAtivo(ativo);
        return modo;
    }
}
