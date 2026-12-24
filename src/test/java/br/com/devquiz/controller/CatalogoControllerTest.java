package br.com.devquiz.controller;

import br.com.devquiz.service.CatalogoService;
import br.com.devquiz.dto.PaginaResponse;
import br.com.devquiz.dto.CategoriaResponse;
import br.com.devquiz.dto.NivelDificuldadeResponse;
import br.com.devquiz.dto.ModoJogoResponse;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CatalogoController.class)
@Import(CorsMvcTestConfig.class)
class CatalogoControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean CatalogoService catalogoService;


    @Test
    void listaCategoriasComPaginacaoPadrao() throws Exception {
        when(catalogoService.listarCategorias(0, 20)).thenReturn(
                new PaginaResponse<>(List.of(new CategoriaResponse(1L, "Java", "Linguagem", "simple-icons:java")),
                        0, 20, 1, 1));
        mvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].nome").value("Java"))
                .andExpect(jsonPath("$.conteudo[0].icone").value("simple-icons:java"));
    }

    @Test
    void listaNiveisDeDificuldade() throws Exception {
        when(catalogoService.listarNiveisDificuldade()).thenReturn(List.of(
                new NivelDificuldadeResponse(2L, "Médio", NivelDificuldadeTipo.MEDIO,
                        new BigDecimal("20.00"), null)));
        mvc.perform(get("/api/niveis-dificuldade"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].tipo").value("MEDIO"));
    }

    @Test
    void listaModosDeJogoSerializaCodigo() throws Exception {
        when(catalogoService.listarModosJogo()).thenReturn(List.of(
                new ModoJogoResponse("TRADICIONAL", "Tradicional", "Modo padrão")));
        mvc.perform(get("/api/modos-jogo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].codigo").value("TRADICIONAL"));
    }

    @Test
    void listaModosDeJogoComStatus200() throws Exception {
        when(catalogoService.listarModosJogo()).thenReturn(List.of());
        mvc.perform(get("/api/modos-jogo"))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void corsPermiteOrigemDeDesenvolvimentoConfigurada() throws Exception {
        when(catalogoService.listarModosJogo()).thenReturn(List.of());
        mvc.perform(get("/api/modos-jogo").header("Origin", "http://localhost:5173"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }

    @Test
    void corsNaoAutorizaOrigemForaDosPadroesConfigurados() throws Exception {
        when(catalogoService.listarModosJogo()).thenReturn(List.of());
        mvc.perform(get("/api/modos-jogo").header("Origin", "https://site-nao-autorizado.example"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void corsRespondePreflightComMetodosPermitidos() throws Exception {
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options("/api/modos-jogo")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().exists("Access-Control-Allow-Origin"))
                .andExpect(header().string("Access-Control-Allow-Methods", org.hamcrest.Matchers.containsString("POST")));
    }
}
