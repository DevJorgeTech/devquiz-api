package br.com.devquiz.geracao;

import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;

/**
 * Parametros ja validados para gerar uma partida. A validacao (usuario ativo, nivel ativo,
 * quantidade e categorias) e responsabilidade de quem chama o gerador.
 *
 * <p>Interface selada: cada modo de jogo tem o seu tipo de parametros, que carrega o que e
 * especifico do modo. A lista de tipos permitidos ({@code permits}) obriga o compilador a apontar
 * todos os pontos a revisar quando um novo modo for incluido.
 */
public sealed interface ParametrosGeracao permits ParametrosGeracaoTradicional {

    /** Modo de jogo ao qual estes parametros se aplicam. */
    ModoJogo modo();

    /** Registro do modo em MODO_PARTIDA (ativo), gravado na partida gerada. */
    ModoPartida modoPartida();

    /** Jogador da partida. */
    Usuario usuario();

    /** Nivel de dificuldade escolhido para a partida. */
    NivelDificuldade nivel();

    /** Tipo Java do nivel escolhido (criterios de selecao). */
    NivelDificuldadeTipo tipo();

    /** Total de perguntas da partida. */
    int quantidade();
}
