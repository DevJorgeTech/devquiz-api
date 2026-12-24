package br.com.devquiz.validacao;

import br.com.devquiz.dto.IniciarPartidaRequest;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.geracao.ParametrosGeracao;

/**
 * Strategy: valida os parametros especificos de uma modalidade e os converte em parametros prontos
 * para a etapa de geracao da partida.
 *
 * <p>Nao gera nem persiste a partida. Essas responsabilidades permanecem em suas camadas proprias.
 */
public interface EstrategiaValidacaoParametrosPartida {

    /** Modalidade atendida por esta estrategia. */
    ModoJogo modo();

    /** Valida a requisicao e monta os parametros de geracao da modalidade. */
    ParametrosGeracao validar(IniciarPartidaRequest request, ContextoValidacaoPartida contexto);
}
