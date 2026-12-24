package br.com.devquiz.config;

import java.util.List;

/**
 * Nomes (chaves) de TODOS os caches do projeto.
 *
 * <p>Regra do projeto: cada cache deve ser declarado em {@code devquiz.cache.caches} no
 * {@code application.yml}, com o seu {@code ttl}. A aplicacao nao sobe se um nome desta lista nao
 * estiver declarado la, e um teste garante a mesma regra no build.
 *
 * <p>Para criar um cache: (1) acrescente a constante e inclua-a em {@link #TODOS};
 * (2) declare-a no {@code application.yml}; (3) use {@code @Cacheable(cacheNames = CacheNomes.X)}.
 */
public final class CacheNomes {

    /** Catalogo de modos de jogo disponiveis (GET /api/modos-jogo). */
    public static final String MODOS_JOGO = "modos-jogo";

    /** Catalogo paginado de categorias ativas (GET /api/categorias). */
    public static final String CATEGORIAS = "categorias";

    /** Catalogo de niveis de dificuldade ativos (GET /api/niveis-dificuldade). */
    public static final String NIVEIS_DIFICULDADE = "niveis-dificuldade";

    /** Todos os caches do projeto. */
    public static final List<String> TODOS = List.of(MODOS_JOGO, CATEGORIAS, NIVEIS_DIFICULDADE);

    private CacheNomes() {
    }
}
