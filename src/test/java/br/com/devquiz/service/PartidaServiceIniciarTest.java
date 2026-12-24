package br.com.devquiz.service;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.dto.IniciarPartidaRequest;
import br.com.devquiz.dto.ParametrosTradicionalRequest;
import br.com.devquiz.entity.Categoria;
import br.com.devquiz.entity.ModoPartida;
import br.com.devquiz.entity.NivelDificuldade;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.Usuario;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.exception.RequisicaoInvalidaException;
import br.com.devquiz.geracao.GeradorDePartida;
import br.com.devquiz.geracao.ParametrosGeracao;
import br.com.devquiz.repository.CategoriaRepository;
import br.com.devquiz.repository.ModoPartidaRepository;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import br.com.devquiz.repository.PartidaPerguntaAlternativaRepository;
import br.com.devquiz.repository.PartidaPerguntaRepository;
import br.com.devquiz.repository.PartidaRepository;
import br.com.devquiz.repository.RespostaPartidaRepository;
import br.com.devquiz.repository.UsuarioRepository;
import br.com.devquiz.support.ModosParaTeste;
import br.com.devquiz.validacao.EstrategiaValidacaoFactory;
import br.com.devquiz.validacao.EstrategiaValidacaoTradicional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Validacao por modo e orquestracao de {@code PartidaService.iniciar}. */
class PartidaServiceIniciarTest {

    private GeradorDePartida gerador;
    private UsuarioRepository usuarioRepository;
    private CategoriaRepository categoriaRepository;
    private NivelDificuldadeRepository nivelRepository;
    private ModoPartidaRepository modoRepository;
    private PartidaRepository partidaRepository;
    private PartidaService service;

    private Usuario usuario;
    private NivelDificuldade nivel;
    private Categoria categoria;
    private ModoPartida modoTradicional;

    @BeforeEach
    void preparar() {
        gerador = mock(GeradorDePartida.class);
        usuarioRepository = mock(UsuarioRepository.class);
        categoriaRepository = mock(CategoriaRepository.class);
        nivelRepository = mock(NivelDificuldadeRepository.class);
        modoRepository = mock(ModoPartidaRepository.class);
        partidaRepository = mock(PartidaRepository.class);
        EstrategiaValidacaoTradicional estrategia = new EstrategiaValidacaoTradicional(
                new PartidaProperties(5, 10, 30), categoriaRepository);
        EstrategiaValidacaoFactory factory = new EstrategiaValidacaoFactory(java.util.List.of(estrategia));
        service = new PartidaService(gerador, factory, usuarioRepository, nivelRepository, modoRepository,
                partidaRepository, mock(PartidaPerguntaRepository.class),
                mock(PartidaPerguntaAlternativaRepository.class), mock(RespostaPartidaRepository.class));

        usuario = new Usuario();
        nivel = new NivelDificuldade();
        nivel.setNome("Médio");
        nivel.setPontosAcerto(new BigDecimal("20"));
        categoria = new Categoria();
        categoria.setId(7L);
        modoTradicional = ModosParaTeste.tradicional();
        when(modoRepository.findByCodigo("TRADICIONAL")).thenReturn(Optional.of(modoTradicional));
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(nivelRepository.findById(2L)).thenReturn(Optional.of(nivel));
        when(categoriaRepository.findById(7L)).thenReturn(Optional.of(categoria));
    }

    private static IniciarPartidaRequest request(ModoJogo modo, Long categoriaId, Integer quantidade) {
        return new IniciarPartidaRequest(modo, 1L, 2L,
                new ParametrosTradicionalRequest(categoriaId, quantidade));
    }

    private Partida partidaGerada() {
        Partida partida = new Partida();
        partida.setUsuario(usuario);
        partida.setNivelDificuldade(nivel);
        partida.setModoPartida(modoTradicional);
        return partida;
    }

    @Test
    void modoAusenteRejeitaRequisicaoAntesDeConsultarDependencias() {
        RequisicaoInvalidaException erro = assertThrows(RequisicaoInvalidaException.class,
                () -> service.iniciar(request(null, 7L, 10)));

        assertEquals("O campo modo é obrigatório.", erro.getMessage());
        verifyNoInteractions(usuarioRepository, nivelRepository, modoRepository, categoriaRepository,
                gerador, partidaRepository);
    }

    @Test
    void modoTradicionalExplicitoIniciaPartida() {
        when(gerador.gerar(any())).thenReturn(partidaGerada());

        service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 12));

        ArgumentCaptor<ParametrosGeracao> captor = ArgumentCaptor.forClass(ParametrosGeracao.class);
        verify(gerador).gerar(captor.capture());
        assertEquals(12, captor.getValue().quantidade());
    }

    @Test
    void semCategoriaFalhaDepoisDasValidacoesComunsSemConsultarCategoriaOuGerador() {
        RequisicaoInvalidaException erro = assertThrows(RequisicaoInvalidaException.class,
                () -> service.iniciar(request(ModoJogo.TRADICIONAL, null, 5)));

        assertEquals("O campo categoriaId é obrigatório no modo TRADICIONAL.", erro.getMessage());
        verifyNoInteractions(categoriaRepository, gerador);
        verify(usuarioRepository).findById(1L);
        verify(nivelRepository).findById(2L);
        verify(modoRepository).findByCodigo("TRADICIONAL");
    }

    @Test
    void quantidadeAcimaDoMaximoNaoGeraPartida() {
        assertThrows(RegraNegocioException.class, () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 31)));

        verify(gerador, never()).gerar(any());
        verify(partidaRepository, never()).save(any());
    }

    @Test
    void usuarioInexistenteRetornaNaoEncontrado() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));
    }

    @Test
    void usuarioInativoNaoInicia() {
        usuario.setAtivo(false);

        assertThrows(RegraNegocioException.class, () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));
        verify(gerador, never()).gerar(any());
    }

    @Test
    void nivelInexistenteRetornaNaoEncontrado() {
        when(nivelRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));
        verify(gerador, never()).gerar(any());
    }

    @Test
    void nivelInativoNaoInicia() {
        nivel.setAtivo(false);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));

        assertEquals("Nível de dificuldade inativo.", erro.getMessage());
        verify(gerador, never()).gerar(any());
    }

    @Test
    void categoriaInexistenteRetornaNaoEncontrado() {
        when(categoriaRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));
    }

    @Test
    void categoriaInativaNaoInicia() {
        categoria.setAtivo(false);

        assertThrows(RegraNegocioException.class, () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));
        verify(gerador, never()).gerar(any());
    }

    @Test
    void modoInativoNaoInicia() {
        modoTradicional.setAtivo(false);

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));

        assertEquals("O modo de jogo TRADICIONAL está indisponível.", erro.getMessage());
        verify(gerador, never()).gerar(any());
    }

    @Test
    void modoNaoCadastradoNaoInicia() {
        when(modoRepository.findByCodigo("TRADICIONAL")).thenReturn(Optional.empty());

        RegraNegocioException erro = assertThrows(RegraNegocioException.class,
                () -> service.iniciar(request(ModoJogo.TRADICIONAL, 7L, 5)));

        assertEquals("O modo de jogo TRADICIONAL não está cadastrado.", erro.getMessage());
        verify(gerador, never()).gerar(any());
    }
}
