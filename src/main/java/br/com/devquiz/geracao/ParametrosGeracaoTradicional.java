package br.com.devquiz.geracao;

import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;

import java.util.Objects;

/**
 * Parametros da partida tradicional: toda partida tem exatamente uma categoria (RN052).
 *
 * @param modoPartida registro do modo TRADICIONAL em MODO_PARTIDA
 * @param usuario     jogador da partida
 * @param nivel       nivel de dificuldade escolhido para a partida
 * @param tipo        tipo Java do nivel escolhido
 * @param quantidade  total de perguntas da partida
 * @param categoria   categoria das perguntas
 */
public record ParametrosGeracaoTradicional(ModoPartida modoPartida, Usuario usuario, NivelDificuldade nivel,
                                           NivelDificuldadeTipo tipo, int quantidade,
                                           Categoria categoria) implements ParametrosGeracao {

    public ParametrosGeracaoTradicional {
        Objects.requireNonNull(modoPartida, "modoPartida");
        Objects.requireNonNull(usuario, "usuario");
        Objects.requireNonNull(nivel, "nivel");
        Objects.requireNonNull(tipo, "tipo");
        Objects.requireNonNull(categoria, "categoria");
        if (!ModoJogo.TRADICIONAL.name().equals(modoPartida.getCodigo())) {
            throw new IllegalArgumentException("O registro de modo informado não é o TRADICIONAL: "
                    + modoPartida.getCodigo());
        }
    }

    @Override
    public ModoJogo modo() {
        return ModoJogo.TRADICIONAL;
    }
}
