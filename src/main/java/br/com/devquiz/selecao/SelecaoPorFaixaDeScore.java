package br.com.devquiz.selecao;

import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Selecao de distratores por criterios estritos (RN029, RN030): somente candidatos cuja
 * compatibilidade e dificuldade estejam, ambas, dentro das faixas do nivel da partida (limites
 * inclusivos). Entre os elegiveis, a escolha e aleatoria. Sem candidatos suficientes, a pergunta
 * nao pode ser usada naquela partida.
 */
@Component
public class SelecaoPorFaixaDeScore implements SelecaoDistratores {

    private final RandomGenerator random;

    public SelecaoPorFaixaDeScore(RandomGenerator random) {
        this.random = random;
    }

    @Override
    public Optional<List<CandidatoAlternativa>> selecionar(List<CandidatoAlternativa> candidatos,
                                                           NivelDificuldadeTipo nivel,
                                                           int quantidade) {
        if (quantidade <= 0) {
            return Optional.of(List.of());
        }
        List<CandidatoAlternativa> elegiveis = new ArrayList<>(candidatos.stream()
                .filter(c -> nivel.faixaCompatibilidade().contem(c.compatibilidade().doubleValue()))
                .filter(c -> nivel.faixaDificuldade().contem(c.dificuldade().doubleValue()))
                .toList());
        if (elegiveis.size() < quantidade) {
            return Optional.empty();
        }
        Collections.shuffle(elegiveis, random);
        return Optional.of(List.copyOf(elegiveis.subList(0, quantidade)));
    }
}
