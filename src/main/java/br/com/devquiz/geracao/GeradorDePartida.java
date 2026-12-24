package br.com.devquiz.geracao;

import br.com.devquiz.entity.Partida;
import org.springframework.stereotype.Component;

/**
 * Ponto unico de geracao de partidas. Escolhe a estrategia do modo de jogo (via
 * {@link EstrategiaGeracaoFactory}) e delega a geracao a ela.
 *
 * <p>Responsabilidade exclusiva: gerar a partida em memoria. Validar a requisicao, persistir e
 * montar a resposta ficam com o {@code PartidaService}.
 */
@Component
public class GeradorDePartida {

    private final EstrategiaGeracaoFactory factory;

    public GeradorDePartida(EstrategiaGeracaoFactory factory) {
        this.factory = factory;
    }

    public Partida gerar(ParametrosGeracao parametros) {
        return factory.obter(parametros.modo()).gerar(parametros);
    }
}
