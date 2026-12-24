package br.com.devquiz.validacao;

import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.dto.IniciarPartidaRequest;
import br.com.devquiz.dto.ParametrosTradicionalRequest;
import br.com.devquiz.entity.*;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.exception.RegraNegocioException;
import br.com.devquiz.exception.RequisicaoInvalidaException;
import br.com.devquiz.geracao.ParametrosGeracaoTradicional;
import br.com.devquiz.repository.CategoriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EstrategiaValidacaoTradicionalTest {
    @Mock CategoriaRepository categoriaRepository;
    private EstrategiaValidacaoTradicional estrategia;

    @org.junit.jupiter.api.BeforeEach
    void setUp() { estrategia = new EstrategiaValidacaoTradicional(new PartidaProperties(5, 10, 30), categoriaRepository); }

    private ContextoValidacaoPartida contexto() {
        ModoPartida modo = new ModoPartida(); modo.setCodigo("TRADICIONAL");
        Usuario usuario = new Usuario();
        NivelDificuldade nivel = new NivelDificuldade();
        nivel.setNome("Médio"); nivel.setPontosAcerto(new BigDecimal("20.00"));
        return new ContextoValidacaoPartida(modo, usuario, nivel);
    }

    @Test void identificaModoTradicional() { assertEquals(ModoJogo.TRADICIONAL, estrategia.modo()); }

    @Test void aplicaQuantidadePadraoQuandoNaoInformada() {
        Categoria categoria = new Categoria(); categoria.setId(3L); categoria.setAtivo(true);
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(categoria));
        var request = new IniciarPartidaRequest(ModoJogo.TRADICIONAL, 1L, 2L,
                new ParametrosTradicionalRequest(3L, null));
        var parametros = (ParametrosGeracaoTradicional) estrategia.validar(request, contexto());
        assertEquals(10, parametros.quantidade());
        assertEquals(categoria, parametros.categoria());
    }

    @Test void rejeitaParametrosDeOutroModo() {
        var request = new IniciarPartidaRequest(ModoJogo.TRADICIONAL, 1L, 2L, null);
        assertThrows(RequisicaoInvalidaException.class, () -> estrategia.validar(request, contexto()));
    }

    @Test void rejeitaCategoriaAusente() {
        var request = new IniciarPartidaRequest(ModoJogo.TRADICIONAL, 1L, 2L,
                new ParametrosTradicionalRequest(null, 5));
        assertThrows(RequisicaoInvalidaException.class, () -> estrategia.validar(request, contexto()));
        verifyNoInteractions(categoriaRepository);
    }

    @Test void rejeitaQuantidadeAcimaDoMaximo() {
        var request = new IniciarPartidaRequest(ModoJogo.TRADICIONAL, 1L, 2L,
                new ParametrosTradicionalRequest(3L, 31));
        assertThrows(RegraNegocioException.class, () -> estrategia.validar(request, contexto()));
        verifyNoInteractions(categoriaRepository);
    }

    @Test void rejeitaCategoriaInexistenteOuInativa() {
        var request = new IniciarPartidaRequest(ModoJogo.TRADICIONAL, 1L, 2L,
                new ParametrosTradicionalRequest(3L, 5));
        when(categoriaRepository.findById(3L)).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> estrategia.validar(request, contexto()));
        Categoria inativa = new Categoria(); inativa.setAtivo(false);
        when(categoriaRepository.findById(3L)).thenReturn(Optional.of(inativa));
        assertThrows(RegraNegocioException.class, () -> estrategia.validar(request, contexto()));
    }
}
