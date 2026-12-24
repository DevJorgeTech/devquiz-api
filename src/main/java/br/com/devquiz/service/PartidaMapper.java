package br.com.devquiz.service;

import br.com.devquiz.dto.AlternativaApresentadaResponse;
import br.com.devquiz.dto.NivelDificuldadeResponse;
import br.com.devquiz.dto.PartidaPerguntaResponse;
import br.com.devquiz.dto.PartidaResponse;
import br.com.devquiz.dto.ResultadoRespostaResponse;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.RespostaPartida;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Monta as respostas da API a partir do historico da partida (snapshots).
 * Nunca expoe qual alternativa e a correta antes de a pergunta ser respondida.
 */
final class PartidaMapper {

    private PartidaMapper() {
    }

    static PartidaResponse paraResponse(Partida partida, List<PartidaPergunta> perguntas,
                                        Collection<RespostaPartida> respostas) {
        Map<Long, RespostaPartida> respostaPorPergunta = respostas.stream()
                .collect(Collectors.toMap(r -> r.getPartidaPergunta().getId(), Function.identity()));

        List<PartidaPerguntaResponse> itens = perguntas.stream()
                .map(pp -> paraPergunta(pp, respostaPorPergunta.get(pp.getId())))
                .toList();

        return new PartidaResponse(partida.getId(), partida.getModoPartida().getCodigo(), partida.getStatus(),
                NivelDificuldadeResponse.de(partida.getNivelDificuldade()),
                partida.getDataInicio(), partida.getDataFim(), partida.getPontuacaoTotal(),
                perguntas.size(), respostaPorPergunta.size(), itens);
    }

    static PartidaPerguntaResponse paraPergunta(PartidaPergunta pp, RespostaPartida resposta) {
        var alternativas = pp.getAlternativasApresentadas().stream()
                .map(AlternativaApresentadaResponse::de)
                .toList();
        return new PartidaPerguntaResponse(pp.getId(), pp.getOrdem(), pp.getDescricaoSnapshot(),
                pp.getNomeNivelSnapshot(), pp.getPontosSnapshot(), alternativas,
                resposta == null ? null : paraResultado(pp, resposta));
    }

    static ResultadoRespostaResponse paraResultado(PartidaPergunta pp, RespostaPartida resposta) {
        return new ResultadoRespostaResponse(pp.getId(), resposta.getAlternativa().getId(),
                resposta.getCorreta(), resposta.getPontosObtidos(), pp.getAlternativaCorreta().getId(),
                resposta.getDataResposta());
    }
}
