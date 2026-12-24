package br.com.devquiz.validacao;

import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.geracao.EstrategiaGeracaoFactory;
import org.springframework.stereotype.Component;

/**
 * Valida durante a inicializacao se cada modo declarado possui as duas estrategias obrigatorias.
 * Uma modalidade incompleta impede a aplicacao de subir, em vez de falhar apenas na primeira partida.
 */
@Component
public class ConsistenciaEstrategiasModoJogo {

    public ConsistenciaEstrategiasModoJogo(
            EstrategiaValidacaoFactory validacaoFactory,
            EstrategiaGeracaoFactory geracaoFactory) {
        for (ModoJogo modo : ModoJogo.values()) {
            if (!validacaoFactory.suporta(modo)) {
                throw new IllegalStateException(
                        "O modo " + modo + " nao possui estrategia de validacao.");
            }
            if (!geracaoFactory.suporta(modo)) {
                throw new IllegalStateException(
                        "O modo " + modo + " nao possui estrategia de geracao.");
            }
        }
    }
}
