package br.com.devquiz.validacao;

import br.com.devquiz.entity.enums.ModoJogo;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Localiza a estrategia responsavel por validar e preparar os parametros de cada modalidade. */
@Component
public class EstrategiaValidacaoFactory {

    private final Map<ModoJogo, EstrategiaValidacaoParametrosPartida> estrategias =
            new EnumMap<>(ModoJogo.class);

    public EstrategiaValidacaoFactory(List<EstrategiaValidacaoParametrosPartida> disponiveis) {
        for (EstrategiaValidacaoParametrosPartida estrategia : disponiveis) {
            EstrategiaValidacaoParametrosPartida anterior = estrategias.put(estrategia.modo(), estrategia);
            if (anterior != null) {
                throw new IllegalStateException("Mais de uma estratégia de validação para o modo "
                        + estrategia.modo() + ": " + anterior.getClass().getSimpleName()
                        + " e " + estrategia.getClass().getSimpleName());
            }
        }
    }

    public boolean suporta(ModoJogo modo) {
        return estrategias.containsKey(modo);
    }

    public EstrategiaValidacaoParametrosPartida obter(ModoJogo modo) {
        EstrategiaValidacaoParametrosPartida estrategia = estrategias.get(modo);
        if (estrategia == null) {
            throw new IllegalStateException("Nenhuma estratégia de validação registrada para o modo " + modo);
        }
        return estrategia;
    }
}
