package br.com.devquiz.geracao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo.FaixaScore;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import br.com.devquiz.repository.PerguntaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

/**
 * Entrega as perguntas de um {@link PedidoDePerguntas}: busca no banco as perguntas ELEGIVEIS,
 * sorteia entre elas e monta cada uma com o {@link MontadorDePergunta}. E independente do modo de
 * jogo e pode ser reutilizado por qualquer estrategia de geracao.
 *
 * <p>Como a elegibilidade e decidida no banco (uma consulta por pedido), a falta de perguntas e
 * detectada antes de qualquer montagem; o descarte durante a montagem so ocorre se o cadastro
 * mudar nesse intervalo. Em qualquer falha, nenhuma partida incompleta e produzida.
 */
@Component
@RequiredArgsConstructor
public class SelecionadorDePerguntas {

    private final NivelDificuldadeRepository nivelDificuldadeRepository;
    private final PerguntaRepository perguntaRepository;
    private final MontadorDePergunta montadorDePergunta;
    private final PartidaProperties propriedades;
    private final RandomGenerator random;

    /** Niveis ativos, indexados por tipo. Carregue uma vez por geracao. */
    public NiveisAtivos carregarNiveisAtivos() {
        return new NiveisAtivos(nivelDificuldadeRepository.findByAtivoOrderByPontosAcertoAsc(Boolean.TRUE).stream()
                .collect(Collectors.toMap(NivelDificuldade::tipo, Function.identity(), (a, b) -> a)));
    }

    /**
     * @return exatamente {@code pedido.quantidade()} perguntas montadas, sem repeticao
     * @throws RegraNegocioException se nao houver perguntas elegiveis suficientes
     */
    public List<PartidaPergunta> selecionar(PedidoDePerguntas pedido) {
        List<Long> elegiveis = sortearElegiveis(pedido);
        if (elegiveis.size() < pedido.quantidade()) {
            throw perguntasInsuficientes(pedido, elegiveis.size());
        }

        List<PartidaPergunta> montadas = new ArrayList<>();
        for (Long perguntaId : elegiveis) {
            if (montadas.size() >= pedido.quantidade()) {
                break;
            }
            montadorDePergunta.montar(perguntaId, pedido.tipoPartida()).ifPresent(montadas::add);
        }
        if (montadas.size() < pedido.quantidade()) {
            throw perguntasInsuficientes(pedido, montadas.size());
        }
        return montadas;
    }

    /**
     * Ids das perguntas ativas do nivel (RN006), da categoria do pedido, que tem uma correta e
     * distratores suficientes dentro das faixas do nivel da partida (RN029/RN030/RN034), embaralhados.
     */
    private List<Long> sortearElegiveis(PedidoDePerguntas pedido) {
        FaixaScore compatibilidade = pedido.tipoPartida().faixaCompatibilidade();
        FaixaScore dificuldade = pedido.tipoPartida().faixaDificuldade();

        List<Long> encontradas = perguntaRepository.findIdsElegiveis(
                Boolean.TRUE, Boolean.TRUE, Boolean.FALSE, pedido.nivelPergunta().getId(),
                pedido.categoria().getId(),
                BigDecimal.valueOf(compatibilidade.minimo()), BigDecimal.valueOf(compatibilidade.maximo()),
                BigDecimal.valueOf(dificuldade.minimo()), BigDecimal.valueOf(dificuldade.maximo()),
                propriedades.distratoresPorPergunta());

        List<Long> elegiveis = new ArrayList<>(encontradas);
        Collections.shuffle(elegiveis, random);
        return elegiveis;
    }

    private RegraNegocioException perguntasInsuficientes(PedidoDePerguntas pedido, int disponiveis) {
        return new RegraNegocioException(String.format(
                "Não há perguntas suficientes na categoria %s, de nível %s, com alternativas que atendam aos "
                        + "critérios da partida %s (necessárias: %d, disponíveis: %d).",
                pedido.categoria().getNome(), pedido.tipoPergunta().getNomeExibicao(),
                pedido.tipoPartida().getNomeExibicao(), pedido.quantidade(), disponiveis));
    }
}
