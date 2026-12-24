package br.com.devquiz.geracao;

import br.com.devquiz.entity.enums.ModoJogo;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Factory: entrega a {@link EstrategiaGeracaoPartida} correspondente a um {@link ModoJogo}.
 *
 * <p>As estrategias sao descobertas pelo Spring; incluir um novo modo exige apenas um novo valor
 * em {@link ModoJogo} e uma nova implementacao anotada com {@code @Component}, sem alterar esta
 * classe nem o {@link GeradorDePartida}. A inicializacao falha se dois beans declararem o mesmo modo.
 */
@Component
public class EstrategiaGeracaoFactory {

    private final Map<ModoJogo, EstrategiaGeracaoPartida> estrategias = new EnumMap<>(ModoJogo.class);

    public EstrategiaGeracaoFactory(List<EstrategiaGeracaoPartida> disponiveis) {
        for (EstrategiaGeracaoPartida estrategia : disponiveis) {
            EstrategiaGeracaoPartida anterior = estrategias.put(estrategia.modo(), estrategia);
            if (anterior != null) {
                throw new IllegalStateException("Mais de uma estratégia de geração para o modo "
                        + estrategia.modo() + ": " + anterior.getClass().getSimpleName()
                        + " e " + estrategia.getClass().getSimpleName());
            }
        }
    }

    /** Indica se a aplicacao possui estrategia de geracao para o modo. */
    public boolean suporta(ModoJogo modo) {
        return estrategias.containsKey(modo);
    }

    public EstrategiaGeracaoPartida obter(ModoJogo modo) {
        EstrategiaGeracaoPartida estrategia = estrategias.get(modo);
        if (estrategia == null) {
            throw new IllegalStateException("Nenhuma estratégia de geração registrada para o modo " + modo);
        }
        return estrategia;
    }
}
