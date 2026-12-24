package br.com.devquiz.geracao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.PartidaPerguntaAlternativa;
import br.com.devquiz.entity.Pergunta;
import br.com.devquiz.entity.PerguntaAlternativa;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.repository.PerguntaAlternativaRepository;
import br.com.devquiz.repository.PerguntaRepository;
import br.com.devquiz.selecao.CandidatoAlternativa;
import br.com.devquiz.selecao.SelecaoDistratores;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

/**
 * Monta UMA pergunta de partida: sorteia a alternativa correta, escolhe os distratores, embaralha
 * as opcoes e registra os snapshots. E independente do modo de jogo, entao qualquer estrategia
 * de geracao pode reutiliza-lo.
 */
@Component
@RequiredArgsConstructor
public class MontadorDePergunta {

    private final PartidaProperties propriedades;
    private final RandomGenerator random;
    private final SelecaoDistratores selecaoDistratores;
    private final PerguntaRepository perguntaRepository;
    private final PerguntaAlternativaRepository perguntaAlternativaRepository;

    /** Alternativas ativas de uma pergunta, separadas por veracidade. */
    private record AlternativasDaPergunta(List<PerguntaAlternativa> corretas,
                                          List<PerguntaAlternativa> incorretas) {
    }

    /**
     * Monta uma pergunta usando somente as alternativas ja associadas a ela (secao 4.2.3).
     * Retorna vazio quando a pergunta nao tem uma correta e distratores suficientes dentro das
     * faixas do nivel da partida (RN034).
     */
    public Optional<PartidaPergunta> montar(Long perguntaId, NivelDificuldadeTipo tipoPartida) {
        Optional<Pergunta> pergunta = perguntaRepository.findComNivelById(perguntaId);
        if (pergunta.isEmpty()) {
            return Optional.empty();
        }

        AlternativasDaPergunta alternativas = buscarAlternativasAtivas(perguntaId);
        if (alternativas.corretas().isEmpty()) {
            return Optional.empty();
        }

        Optional<List<PerguntaAlternativa>> distratores = escolherDistratores(alternativas.incorretas(), tipoPartida);
        if (distratores.isEmpty()) {
            return Optional.empty();
        }

        PerguntaAlternativa correta = sortearCorreta(alternativas.corretas());
        List<PerguntaAlternativa> opcoes = embaralharOpcoes(correta, distratores.get());
        return Optional.of(criarPartidaPergunta(pergunta.get(), correta, opcoes));
    }

    private AlternativasDaPergunta buscarAlternativasAtivas(Long perguntaId) {
        Map<Boolean, List<PerguntaAlternativa>> porVeracidade = perguntaAlternativaRepository
                .findByPerguntaIdAndAlternativaAtiva(perguntaId, Boolean.TRUE).stream()
                .collect(Collectors.partitioningBy(pa -> Boolean.TRUE.equals(pa.getCorreta())));
        return new AlternativasDaPergunta(porVeracidade.get(true), porVeracidade.get(false));
    }

    /**
     * Escolhe os distratores dentro das faixas de dificuldade e compatibilidade do nivel da
     * partida (RN029/RN030). Vazio se nao houver distratores suficientes.
     */
    private Optional<List<PerguntaAlternativa>> escolherDistratores(List<PerguntaAlternativa> incorretas,
                                                                    NivelDificuldadeTipo tipoPartida) {
        int necessarios = propriedades.distratoresPorPergunta();
        Map<Long, PerguntaAlternativa> porAlternativa = incorretas.stream()
                .collect(Collectors.toMap(pa -> pa.getAlternativa().getId(), Function.identity()));
        List<CandidatoAlternativa> candidatos = incorretas.stream()
                .map(pa -> new CandidatoAlternativa(pa.getAlternativa().getId(),
                        pa.getCompatibilidade(), pa.getDificuldade()))
                .toList();

        return selecaoDistratores.selecionar(candidatos, tipoPartida, necessarios)
                .map(escolhidos -> escolhidos.stream()
                        .map(c -> porAlternativa.get(c.alternativaId()))
                        .toList());
    }

    /** RN028: correta sorteada entre as cadastradas como corretas da pergunta. */
    private PerguntaAlternativa sortearCorreta(List<PerguntaAlternativa> corretas) {
        return corretas.get(random.nextInt(corretas.size()));
    }

    /** RN031: a correta e os distratores sao apresentados em ordem aleatoria. */
    private List<PerguntaAlternativa> embaralharOpcoes(PerguntaAlternativa correta,
                                                       List<PerguntaAlternativa> distratores) {
        List<PerguntaAlternativa> opcoes = new ArrayList<>();
        opcoes.add(correta);
        opcoes.addAll(distratores);
        Collections.shuffle(opcoes, random);
        return opcoes;
    }

    /**
     * Registra a pergunta como foi apresentada (snapshots, RN041/RN042). Nivel e pontos sao
     * sempre os da pergunta, nao os da partida (RN040/RN045).
     */
    private PartidaPergunta criarPartidaPergunta(Pergunta pergunta, PerguntaAlternativa correta,
                                                 List<PerguntaAlternativa> opcoes) {
        PartidaPergunta partidaPergunta = new PartidaPergunta();
        partidaPergunta.setPergunta(pergunta);
        partidaPergunta.setAlternativaCorreta(correta.getAlternativa());                // RN032
        partidaPergunta.setDescricaoSnapshot(pergunta.getDescricao());
        partidaPergunta.setNomeNivelSnapshot(pergunta.getNivelDificuldade().getNome());
        partidaPergunta.setPontosSnapshot(pergunta.getNivelDificuldade().getPontosAcerto());

        for (int i = 0; i < opcoes.size(); i++) {
            PerguntaAlternativa opcao = opcoes.get(i);
            partidaPergunta.adicionarAlternativaApresentada(
                    criarAlternativaApresentada(opcao, i + 1, opcao == correta));        // RN033
        }
        return partidaPergunta;
    }

    private PartidaPerguntaAlternativa criarAlternativaApresentada(PerguntaAlternativa opcao,
                                                                   int ordemExibicao, boolean correta) {
        PartidaPerguntaAlternativa apresentada = new PartidaPerguntaAlternativa();
        apresentada.setAlternativa(opcao.getAlternativa());
        apresentada.setOrdemExibicao(ordemExibicao);
        apresentada.setDescricaoSnapshot(opcao.getAlternativa().getDescricao());
        apresentada.setCorretaSnapshot(correta);
        apresentada.setCompatibilidadeSnapshot(opcao.getCompatibilidade());   // RNF010
        apresentada.setDificuldadeSnapshot(opcao.getDificuldade());
        return apresentada;
    }
}
