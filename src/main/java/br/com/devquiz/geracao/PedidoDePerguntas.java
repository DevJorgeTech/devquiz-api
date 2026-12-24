package br.com.devquiz.geracao;

import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;

/**
 * Pedido de N perguntas de UM nivel original dentro de UMA categoria, para uma partida de
 * determinado nivel. E a unidade de trabalho do {@link SelecionadorDePerguntas}: cada estrategia
 * decide quantos pedidos faz e com que quantidades.
 *
 * @param categoria     categoria das perguntas
 * @param nivelPergunta nivel original das perguntas (entidade ativa)
 * @param tipoPergunta  tipo Java do nivel original das perguntas
 * @param tipoPartida   nivel da partida (define as faixas dos distratores)
 * @param quantidade    quantidade de perguntas necessarias
 */
public record PedidoDePerguntas(Categoria categoria, NivelDificuldade nivelPergunta,
                                NivelDificuldadeTipo tipoPergunta, NivelDificuldadeTipo tipoPartida,
                                int quantidade) {
}
