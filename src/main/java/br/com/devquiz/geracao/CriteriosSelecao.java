package br.com.devquiz.geracao;

import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo.FaixaScore;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Criterios efetivamente aplicados na geracao de uma partida. Sao gravados em
 * PARTIDA.DS_CRITERIOS_SELECAO para que o historico preserve com quais parametros a partida foi
 * gerada, mesmo que as faixas e os percentuais sejam recalibrados depois (RNF010).
 *
 * <p>O JSON contem apenas numeros e nomes de enum, sem texto livre, por isso e montado sem
 * dependencias externas. Ao alterar o formato, incremente {@link #VERSAO_ATUAL}.
 *
 * @param versao                    versao do formato/parametros
 * @param modo                      modo de jogo da partida
 * @param nivelPartida              nivel escolhido para a partida
 * @param quantidade                total de perguntas
 * @param alternativasPorPergunta   opcoes por pergunta (1 correta + incorretas)
 * @param categoriaIds              categorias da partida
 * @param distribuicaoNiveis        perguntas por nivel original, conforme a matriz do nivel da partida
 * @param compatibilidadeDistratores faixa de compatibilidade exigida dos distratores
 * @param dificuldadeDistratores    faixa de dificuldade exigida dos distratores
 */
public record CriteriosSelecao(int versao, ModoJogo modo, NivelDificuldadeTipo nivelPartida, int quantidade,
                               int alternativasPorPergunta, List<Long> categoriaIds,
                               Map<NivelDificuldadeTipo, Integer> distribuicaoNiveis,
                               FaixaScore compatibilidadeDistratores, FaixaScore dificuldadeDistratores) {

    /** Versao atual dos criterios gravados. */
    public static final int VERSAO_ATUAL = 1;

    public CriteriosSelecao {
        categoriaIds = List.copyOf(categoriaIds);
        distribuicaoNiveis = new LinkedHashMap<>(distribuicaoNiveis);
    }

    /** Serializa os criterios em JSON (somente numeros e nomes de enum). */
    public String toJson() {
        String categorias = categoriaIds.stream().map(String::valueOf).collect(Collectors.joining(","));
        String distribuicao = distribuicaoNiveis.entrySet().stream()
                .map(e -> "\"" + e.getKey().name() + "\":" + e.getValue())
                .collect(Collectors.joining(","));
        return "{\"versao\":" + versao
                + ",\"modo\":\"" + modo.name() + "\""
                + ",\"nivelPartida\":\"" + nivelPartida.name() + "\""
                + ",\"quantidade\":" + quantidade
                + ",\"alternativasPorPergunta\":" + alternativasPorPergunta
                + ",\"categoriaIds\":[" + categorias + "]"
                + ",\"distribuicaoNiveis\":{" + distribuicao + "}"
                + ",\"faixasDistratores\":{\"compatibilidade\":" + faixa(compatibilidadeDistratores)
                + ",\"dificuldade\":" + faixa(dificuldadeDistratores) + "}}";
    }

    private static String faixa(FaixaScore faixa) {
        return "{\"minimo\":" + faixa.minimo() + ",\"maximo\":" + faixa.maximo() + "}";
    }
}
