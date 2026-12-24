package br.com.devquiz.geracao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.selecao.DistribuicaoPerguntas;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Geracao da partida tradicional: uma unica categoria e a matriz de niveis do nivel da partida
 * (ex.: Dificil = 40% Medio + 60% Dificil). Esta classe so decide QUANTAS perguntas de cada nivel
 * sao necessarias; escolher e montar as perguntas e responsabilidade do
 * {@link SelecionadorDePerguntas} e o fechamento da partida e do {@link MontadorDePartida}.
 */
@Component
@RequiredArgsConstructor
public class GeracaoPartidaTradicional implements EstrategiaGeracaoPartida {

    private final SelecionadorDePerguntas selecionador;
    private final MontadorDePartida montadorDePartida;
    private final PartidaProperties propriedades;

    @Override
    public ModoJogo modo() {
        return ModoJogo.TRADICIONAL;
    }

    @Override
    public Partida gerar(ParametrosGeracao parametros) {
        if (!(parametros instanceof ParametrosGeracaoTradicional tradicional)) {
            throw new IllegalArgumentException(
                    "A estratégia tradicional não atende parâmetros do modo " + parametros.modo());
        }

        Map<NivelDificuldadeTipo, Integer> distribuicao =
                DistribuicaoPerguntas.calcular(tradicional.tipo(), tradicional.quantidade());
        NiveisAtivos niveis = selecionador.carregarNiveisAtivos();

        List<PartidaPergunta> perguntas = new ArrayList<>();
        distribuicao.forEach((tipoPergunta, necessarias) -> {
            if (necessarias > 0) {
                perguntas.addAll(selecionador.selecionar(new PedidoDePerguntas(
                        tradicional.categoria(), niveis.exigir(tipoPergunta), tipoPergunta,
                        tradicional.tipo(), necessarias)));
            }
        });

        return montadorDePartida.montar(tradicional, perguntas, criterios(tradicional, distribuicao));
    }

    private CriteriosSelecao criterios(ParametrosGeracaoTradicional parametros,
                                       Map<NivelDificuldadeTipo, Integer> distribuicao) {
        return new CriteriosSelecao(CriteriosSelecao.VERSAO_ATUAL, parametros.modo(), parametros.tipo(),
                parametros.quantidade(), propriedades.alternativasPorPergunta(),
                List.of(parametros.categoria().getId()), distribuicao,
                parametros.tipo().faixaCompatibilidade(), parametros.tipo().faixaDificuldade());
    }
}
