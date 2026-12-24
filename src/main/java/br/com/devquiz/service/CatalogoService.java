package br.com.devquiz.service;

import br.com.devquiz.config.CacheNomes;
import br.com.devquiz.dto.CategoriaResponse;
import br.com.devquiz.dto.ModoJogoResponse;
import br.com.devquiz.dto.NivelDificuldadeResponse;
import br.com.devquiz.dto.PaginaResponse;
import br.com.devquiz.geracao.EstrategiaGeracaoFactory;
import br.com.devquiz.validacao.EstrategiaValidacaoFactory;
import br.com.devquiz.repository.CategoriaRepository;
import br.com.devquiz.repository.ModoPartidaRepository;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Consultas de apoio para o jogador montar uma partida (somente leitura). */
@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final CategoriaRepository categoriaRepository;
    private final NivelDificuldadeRepository nivelDificuldadeRepository;
    private final ModoPartidaRepository modoPartidaRepository;
    private final EstrategiaGeracaoFactory estrategiaGeracaoFactory;
    private final EstrategiaValidacaoFactory estrategiaValidacaoFactory;

    /**
     * Categorias ativas, paginadas e ordenadas por nome. A chave do cache usa os valores
     * normalizados da paginação, para que parâmetros equivalentes compartilhem a mesma entrada.
     * NM_CATEGORIA é único (UK_CATEGORIA_NOME), tornando a ordenação determinística.
     */
    @Cacheable(cacheNames = CacheNomes.CATEGORIAS,
            key = "T(br.com.devquiz.service.Paginacao).chaveCache(#pagina, #tamanho)")
    @Transactional(readOnly = true)
    public PaginaResponse<CategoriaResponse> listarCategorias(int pagina, int tamanho) {
        var pageable = Paginacao.de(pagina, tamanho, Sort.by("nome"));
        return PaginaResponse.de(categoriaRepository.findByAtivo(Boolean.TRUE, pageable).map(CategoriaResponse::de));
    }

    /**
     * Modos de jogo oferecidos ao jogador: ativos em MODO_PARTIDA e com estrategias de validacao e geracao na
     * aplicacao. Os dados mudam raramente, por isso o resultado fica em cache local (Caffeine); o
     * ttl esta declarado em {@code devquiz.cache.caches.modos-jogo} no application.yml. Alteracoes na
     * tabela aparecem no catalogo apos a expiracao do cache.
     */
    @Cacheable(cacheNames = CacheNomes.MODOS_JOGO)
    @Transactional(readOnly = true)
    public List<ModoJogoResponse> listarModosJogo() {
        return modoPartidaRepository.findByAtivoOrderByIdAsc(Boolean.TRUE).stream()
                .filter(modo -> modo.modoJogo().map(tipo ->
                        estrategiaValidacaoFactory.suporta(tipo) && estrategiaGeracaoFactory.suporta(tipo))
                        .orElse(false))
                .map(ModoJogoResponse::de)
                .toList();
    }

    /**
     * Os niveis de dificuldade sao dados de referencia e mudam raramente; o resultado fica
     * em cache local pelo TTL configurado em devquiz.cache.caches.niveis-dificuldade.
     */
    @Cacheable(cacheNames = CacheNomes.NIVEIS_DIFICULDADE)
    @Transactional(readOnly = true)
    public List<NivelDificuldadeResponse> listarNiveisDificuldade() {
        return nivelDificuldadeRepository.findByAtivoOrderByPontosAcertoAsc(Boolean.TRUE).stream()
                .map(NivelDificuldadeResponse::de)
                .toList();
    }
}