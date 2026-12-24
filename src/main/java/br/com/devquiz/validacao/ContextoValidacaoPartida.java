package br.com.devquiz.validacao;

import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Usuario;

/** Dados comuns ja validados pelo caso de uso antes da validacao especifica do modo. */
public record ContextoValidacaoPartida(
        ModoPartida modoPartida,
        Usuario usuario,
        NivelDificuldade nivelDificuldade
) {
}
