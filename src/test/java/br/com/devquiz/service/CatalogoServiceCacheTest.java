package br.com.devquiz.service;

import br.com.devquiz.config.CacheConfig;
import br.com.devquiz.config.CacheNomes;
import br.com.devquiz.config.CacheProperties;
import br.com.devquiz.dto.ModoJogoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import br.com.devquiz.entity.Partida;
import br.com.devquiz.entity.enums.ModoJogo;
import br.com.devquiz.geracao.EstrategiaGeracaoFactory;
import br.com.devquiz.geracao.EstrategiaGeracaoPartida;
import br.com.devquiz.validacao.EstrategiaValidacaoFactory;
import br.com.devquiz.validacao.EstrategiaValidacaoTradicional;
import br.com.devquiz.config.PartidaProperties;
import br.com.devquiz.geracao.ParametrosGeracao;
import br.com.devquiz.repository.CategoriaRepository;
import br.com.devquiz.repository.ModoPartidaRepository;
import br.com.devquiz.repository.NivelDificuldadeRepository;
import br.com.devquiz.support.ModosParaTeste;
import org.junit.jupiter.api.Test;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Prova que os catalogos de modos, categorias e niveis usam o cache Caffeine (sem banco). */
class CatalogoServiceCacheTest {

    @Configuration
    @Import(CacheConfig.class)
    static class Configuracao {

        @Bean
        CacheProperties cacheProperties() {
            CacheProperties.Configuracao modos = new CacheProperties.Configuracao();
            modos.setTtl(Duration.ofHours(1));
            modos.setMaximumSize(10);
            CacheProperties propriedades = new CacheProperties();
            CacheProperties.Configuracao categorias = new CacheProperties.Configuracao();
            categorias.setTtl(Duration.ofMinutes(10));
            categorias.setMaximumSize(20);
            CacheProperties.Configuracao niveis = new CacheProperties.Configuracao();
            niveis.setTtl(Duration.ofMinutes(10));
            niveis.setMaximumSize(10);
            propriedades.setCaches(Map.of(
                    CacheNomes.MODOS_JOGO, modos,
                    CacheNomes.CATEGORIAS, categorias,
                    CacheNomes.NIVEIS_DIFICULDADE, niveis));
            return propriedades;
        }

        @Bean
        ModoPartidaRepository modoPartidaRepository() {
            ModoPartidaRepository repositorio = mock(ModoPartidaRepository.class);
            when(repositorio.findByAtivoOrderByIdAsc(Boolean.TRUE)).thenReturn(List.of(ModosParaTeste.tradicional()));
            return repositorio;
        }

        @Bean
        EstrategiaGeracaoFactory estrategiaGeracaoFactory() {
            return new EstrategiaGeracaoFactory(List.of(new EstrategiaGeracaoPartida() {
                @Override
                public ModoJogo modo() {
                    return ModoJogo.TRADICIONAL;
                }

                @Override
                public Partida gerar(ParametrosGeracao parametros) {
                    return new Partida();
                }
            }));
        }

        @Bean
        CategoriaRepository categoriaRepository() {
            CategoriaRepository repositorio = mock(CategoriaRepository.class);
            when(repositorio.findByAtivo(org.mockito.ArgumentMatchers.eq(Boolean.TRUE),
                    org.mockito.ArgumentMatchers.any(Pageable.class)))
                    .thenReturn(Page.empty());
            return repositorio;
        }

        @Bean
        NivelDificuldadeRepository nivelDificuldadeRepository() {
            NivelDificuldadeRepository repositorio = mock(NivelDificuldadeRepository.class);
            when(repositorio.findByAtivoOrderByPontosAcertoAsc(Boolean.TRUE)).thenReturn(List.of());
            return repositorio;
        }

        @Bean
        EstrategiaValidacaoFactory estrategiaValidacaoFactory(CategoriaRepository categoriaRepository) {
            return new EstrategiaValidacaoFactory(List.of(
                    new EstrategiaValidacaoTradicional(new PartidaProperties(5, 10, 30), categoriaRepository)));
        }

        @Bean
        CatalogoService catalogoService(CategoriaRepository categoriaRepository,
                                        NivelDificuldadeRepository nivelRepository,
                                        ModoPartidaRepository modoRepository,
                                        EstrategiaGeracaoFactory geracaoFactory,
                                        EstrategiaValidacaoFactory validacaoFactory) {
            return new CatalogoService(categoriaRepository, nivelRepository, modoRepository,
                    geracaoFactory, validacaoFactory);
        }
    }

    @Test
    void asChamadasSeguintesNaoConsultamOBanco() {
        try (AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext(Configuracao.class)) {
            CatalogoService servico = contexto.getBean(CatalogoService.class);
            ModoPartidaRepository repositorio = contexto.getBean(ModoPartidaRepository.class);

            List<ModoJogoResponse> primeira = servico.listarModosJogo();
            List<ModoJogoResponse> segunda = servico.listarModosJogo();
            servico.listarModosJogo();

            assertEquals(1, primeira.size());
            assertEquals(primeira, segunda);
            verify(repositorio, times(1)).findByAtivoOrderByIdAsc(Boolean.TRUE);
        }
    }

    @Test
    void depoisDeLimparOCacheOBancoVoltaASerConsultado() {
        try (AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext(Configuracao.class)) {
            CatalogoService servico = contexto.getBean(CatalogoService.class);
            ModoPartidaRepository repositorio = contexto.getBean(ModoPartidaRepository.class);
            CacheManager gerenciador = contexto.getBean(CacheManager.class);

            servico.listarModosJogo();
            assertNotNull(gerenciador.getCache(CacheNomes.MODOS_JOGO));
            gerenciador.getCache(CacheNomes.MODOS_JOGO).clear();
            servico.listarModosJogo();

            verify(repositorio, times(2)).findByAtivoOrderByIdAsc(Boolean.TRUE);
        }
    }

    @Test
    void categoriasMantemUmaEntradaPorPaginaETamanhoNormalizados() {
        try (AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext(Configuracao.class)) {
            CatalogoService servico = contexto.getBean(CatalogoService.class);
            CategoriaRepository repositorio = contexto.getBean(CategoriaRepository.class);

            servico.listarCategorias(0, 20);
            servico.listarCategorias(0, 20);
            servico.listarCategorias(1, 20);
            servico.listarCategorias(0, 10);
            servico.listarCategorias(-1, 1000);
            servico.listarCategorias(0, 50);
            servico.listarCategorias(0, 1000);

            verify(repositorio, times(4)).findByAtivo(org.mockito.ArgumentMatchers.eq(Boolean.TRUE),
                    org.mockito.ArgumentMatchers.any(Pageable.class));
        }
    }

    @Test
    void niveisDeDificuldadeNaoConsultamOBancoNasChamadasSeguintes() {
        try (AnnotationConfigApplicationContext contexto = new AnnotationConfigApplicationContext(Configuracao.class)) {
            CatalogoService servico = contexto.getBean(CatalogoService.class);
            NivelDificuldadeRepository repositorio = contexto.getBean(NivelDificuldadeRepository.class);

            servico.listarNiveisDificuldade();
            servico.listarNiveisDificuldade();
            servico.listarNiveisDificuldade();

            verify(repositorio, times(1)).findByAtivoOrderByPontosAcertoAsc(Boolean.TRUE);
        }
    }

}
