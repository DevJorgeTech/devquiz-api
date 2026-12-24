package br.com.devquiz.service;

import br.com.devquiz.dto.DesempenhoItemResponse;
import br.com.devquiz.dto.DesempenhoResponse;
import br.com.devquiz.dto.PaginaResponse;
import br.com.devquiz.dto.PartidaResumoResponse;
import br.com.devquiz.exception.RecursoNaoEncontradoException;
import br.com.devquiz.repository.PartidaRepository;
import br.com.devquiz.repository.RespostaPartidaRepository;
import br.com.devquiz.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Historico de partidas (RF014) e desempenho do usuario (RF016). */
@Service
@RequiredArgsConstructor
public class DesempenhoService {

    private final UsuarioRepository usuarioRepository;
    private final PartidaRepository partidaRepository;
    private final RespostaPartidaRepository respostaPartidaRepository;

    @Transactional(readOnly = true)
    public PaginaResponse<PartidaResumoResponse> historico(Long usuarioId, int pagina, int tamanho) {
        garantirUsuario(usuarioId);
        var pageable = Paginacao.de(pagina, tamanho);
        return PaginaResponse.de(partidaRepository.findHistoricoByUsuarioId(usuarioId, Boolean.TRUE, pageable));
    }

    @Transactional(readOnly = true)
    public DesempenhoResponse desempenho(Long usuarioId) {
        garantirUsuario(usuarioId);
        var itens = respostaPartidaRepository.findDesempenhoByUsuarioId(usuarioId, Boolean.TRUE).stream()
                .map(DesempenhoItemResponse::de)
                .toList();
        return new DesempenhoResponse(usuarioId, itens);
    }

    private void garantirUsuario(Long usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new RecursoNaoEncontradoException("Usuário não encontrado: " + usuarioId);
        }
    }
}