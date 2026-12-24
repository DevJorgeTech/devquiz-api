package br.com.devquiz.service;

import br.com.devquiz.dto.DesempenhoProjecao;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.repository.PartidaRepository;
import br.com.devquiz.repository.RespostaPartidaRepository;
import br.com.devquiz.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DesempenhoServiceTest {
    @Mock UsuarioRepository usuarioRepository;
    @Mock PartidaRepository partidaRepository;
    @Mock RespostaPartidaRepository respostaRepository;
    @InjectMocks DesempenhoService service;

    @Test
    void historicoValidaUsuarioEPaginaResultados() {
        when(usuarioRepository.existsById(7L)).thenReturn(true);
        when(partidaRepository.findHistoricoByUsuarioId(eq(7L), eq(true), any()))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        var pagina = service.historico(7L, 0, 10);

        assertNotNull(pagina);
        verify(partidaRepository).findHistoricoByUsuarioId(eq(7L), eq(true), any());
    }

    @Test
    void desempenhoConverteProjecaoECalculaPercentual() {
        when(usuarioRepository.existsById(7L)).thenReturn(true);
        when(respostaRepository.findDesempenhoByUsuarioId(7L, true)).thenReturn(List.of(
                new DesempenhoProjecao(2L, "Java", "Médio", 4L, 3L, new BigDecimal("60.00"))));

        var response = service.desempenho(7L);

        assertEquals(7L, response.usuarioId());
        assertEquals(1, response.itens().size());
        assertEquals(new BigDecimal("75.00"), response.itens().getFirst().taxaAcertoPercentual());
        assertEquals(new BigDecimal("60.00"), response.itens().getFirst().pontos());
    }

    @Test
    void desempenhoSemRespostasRetornaListaVazia() {
        when(usuarioRepository.existsById(7L)).thenReturn(true);
        when(respostaRepository.findDesempenhoByUsuarioId(7L, true)).thenReturn(List.of());
        assertTrue(service.desempenho(7L).itens().isEmpty());
    }

    @Test
    void usuarioInexistenteImpedeConsultaDeHistoricoEDesempenho() {
        when(usuarioRepository.existsById(99L)).thenReturn(false);
        assertThrows(RecursoNaoEncontradoException.class, () -> service.historico(99L, 0, 10));
        assertThrows(RecursoNaoEncontradoException.class, () -> service.desempenho(99L));
        verifyNoInteractions(partidaRepository, respostaRepository);
    }
}
