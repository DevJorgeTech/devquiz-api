package br.com.devquiz.service;

import br.com.devquiz.dto.IniciarPartidaRequest;
import br.com.devquiz.dto.PartidaResponse;
import br.com.devquiz.dto.ResponderRequest;
import br.com.devquiz.dto.RespostaRegistradaResponse;
import br.com.devquiz.dto.ResultadoRespostaResponse;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.PartidaPergunta;
import br.com.devquiz.entity.PartidaPerguntaAlternativa;
import br.com.devquiz.entity.PartidaPerguntaAlternativaId;
import br.com.devquiz.entity.RespostaPartida;
import br.com.devquiz.entity.enums.StatusPartida;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.exception.ConflitoException;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.exception.RequisicaoInvalidaException;
import br.com.devquiz.repository.ModoPartidaRepository;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import br.com.devquiz.repository.UsuarioRepository;
import br.com.devquiz.validacao.ContextoValidacaoPartida;
import br.com.devquiz.geracao.GeradorDePartida;
import br.com.devquiz.geracao.ParametrosGeracao;
import br.com.devquiz.repository.PartidaPerguntaAlternativaRepository;
import br.com.devquiz.repository.PartidaPerguntaRepository;
import br.com.devquiz.repository.PartidaRepository;
import br.com.devquiz.repository.RespostaPartidaRepository;
import br.com.devquiz.validacao.EstrategiaValidacaoFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Casos de uso do jogador: orquestra o inicio da partida (validar, gerar, persistir) e concentra
 * as regras de resposta, finalizacao e consulta. A geracao em si fica no {@link GeradorDePartida}.
 * As operacoes que gravam sao transacionais (RNF007).
 */
@Service
@RequiredArgsConstructor
public class PartidaService {

    private final GeradorDePartida geradorDePartida;
    private final EstrategiaValidacaoFactory estrategiaValidacaoFactory;
    private final UsuarioRepository usuarioRepository;
    private final NivelDificuldadeRepository nivelDificuldadeRepository;
    private final ModoPartidaRepository modoPartidaRepository;
    private final PartidaRepository partidaRepository;
    private final PartidaPerguntaRepository partidaPerguntaRepository;
    private final PartidaPerguntaAlternativaRepository partidaPerguntaAlternativaRepository;
    private final RespostaPartidaRepository respostaPartidaRepository;

    // ------------------------------------------------------------------ iniciar

    /**
     * Exige o modo explicitamente, valida a requisicao conforme a modalidade, gera a partida e a
     * persiste. Se os criterios de geracao nao puderem ser atendidos por completo, nada e gravado.
     */
    @Transactional
    public PartidaResponse iniciar(IniciarPartidaRequest request) {
        ModoJogo modo = request.modo();
        if (modo == null) {
            throw new RequisicaoInvalidaException("O campo modo é obrigatório.");
        }
        ContextoValidacaoPartida contexto = validarDadosComuns(request, modo);
        ParametrosGeracao parametros = estrategiaValidacaoFactory.obter(modo).validar(request, contexto);
        Partida partida = geradorDePartida.gerar(parametros);

        partidaRepository.save(partida);
        return PartidaMapper.paraResponse(partida, partida.getPerguntas(), List.of());
    }


    /** Valida e carrega os dados obrigatorios a qualquer modalidade de partida. */
    private ContextoValidacaoPartida validarDadosComuns(IniciarPartidaRequest request, ModoJogo modo) {
        ModoPartida modoPartida = modoPartidaRepository.findByCodigo(modo.name())
                .orElseThrow(() -> new RegraNegocioException(
                        "O modo de jogo " + modo + " não está cadastrado."));
        if (!Boolean.TRUE.equals(modoPartida.getAtivo())) {
            throw new RegraNegocioException("O modo de jogo " + modo + " está indisponível.");
        }

        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuário não encontrado: " + request.usuarioId()));
        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new RegraNegocioException("Usuário inativo.");
        }

        NivelDificuldade nivel = nivelDificuldadeRepository.findById(request.nivelDificuldadeId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nível de dificuldade não encontrado: " + request.nivelDificuldadeId()));
        if (!Boolean.TRUE.equals(nivel.getAtivo())) {
            throw new RegraNegocioException("Nível de dificuldade inativo.");
        }

        return new ContextoValidacaoPartida(modoPartida, usuario, nivel);
    }

    // ---------------------------------------------------------------- responder

    @Transactional
    public RespostaRegistradaResponse responder(Long partidaId, Long partidaPerguntaId, ResponderRequest request) {
        Partida partida = partidaRepository.findParaAtualizacaoById(partidaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Partida não encontrada: " + partidaId));
        if (partida.getStatus() != StatusPartida.EM_ANDAMENTO) {                         // RN039
            throw new ConflitoException("A partida não está em andamento e não aceita novas respostas.");
        }

        PartidaPergunta partidaPergunta = partidaPerguntaRepository
                .findByIdAndPartidaId(partidaPerguntaId, partidaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Pergunta " + partidaPerguntaId + " não pertence à partida " + partidaId + "."));

        if (respostaPartidaRepository.existsByPartidaPerguntaId(partidaPerguntaId)) {    // RN036
            throw new ConflitoException("Esta pergunta já foi respondida.");
        }

        // RN043: a alternativa escolhida precisa estar entre as apresentadas
        PartidaPerguntaAlternativa escolhida = partidaPerguntaAlternativaRepository
                .findById(new PartidaPerguntaAlternativaId(partidaPerguntaId, request.alternativaId()))
                .orElseThrow(() -> new RegraNegocioException(
                        "A alternativa informada não faz parte das opções apresentadas nesta pergunta."));

        // RN037: comparacao com a alternativa definida como correta naquela rodada
        boolean correta = escolhida.getId().getIdAlternativa()
                .equals(partidaPergunta.getAlternativaCorreta().getId());
        BigDecimal pontos = correta ? partidaPergunta.getPontosSnapshot() : BigDecimal.ZERO;   // RN040/RN045

        RespostaPartida resposta = new RespostaPartida();
        resposta.setPartidaPergunta(partidaPergunta);
        resposta.setAlternativa(escolhida.getAlternativa());
        resposta.setCorreta(correta);
        resposta.setPontosObtidos(pontos);
        resposta.setDataResposta(LocalDateTime.now());
        respostaPartidaRepository.save(resposta);

        partida.setPontuacaoTotal(partida.getPontuacaoTotal().add(pontos));

        int total = (int) partidaPerguntaRepository.countByPartidaId(partidaId);
        int respondidas = (int) respostaPartidaRepository.countByPartidaId(partidaId);
        boolean finalizada = respondidas >= total;
        if (finalizada) {
            encerrar(partida);
        }

        ResultadoRespostaResponse resultado = PartidaMapper.paraResultado(partidaPergunta, resposta);
        return new RespostaRegistradaResponse(resultado, partida.getPontuacaoTotal(), respondidas, total,
                finalizada, partida.getStatus());
    }

    // --------------------------------------------------------------- finalizar

    /** Encerra a partida antes do fim (perguntas nao respondidas ficam sem resposta e sem pontos). */
    @Transactional
    public PartidaResponse finalizar(Long partidaId) {
        Partida partida = partidaRepository.findParaAtualizacaoById(partidaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Partida não encontrada: " + partidaId));
        if (partida.getStatus() == StatusPartida.CANCELADA) {
            throw new ConflitoException("A partida foi cancelada e não pode ser finalizada.");
        }
        if (partida.getStatus() == StatusPartida.EM_ANDAMENTO) {
            encerrar(partida);
        }
        return detalhar(partidaId);
    }

    private void encerrar(Partida partida) {
        partida.setStatus(StatusPartida.FINALIZADA);
        partida.setDataFim(LocalDateTime.now());
    }

    // ---------------------------------------------------------------- consultar

    @Transactional(readOnly = true)
    public PartidaResponse detalhar(Long partidaId) {
        Partida partida = partidaRepository.findComNivelById(partidaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Partida não encontrada: " + partidaId));
        List<PartidaPergunta> perguntas = partidaPerguntaRepository.findDetalhadasByPartidaId(partidaId);
        List<RespostaPartida> respostas = respostaPartidaRepository.findByPartidaId(partidaId);
        return PartidaMapper.paraResponse(partida, perguntas, respostas);
    }
}
