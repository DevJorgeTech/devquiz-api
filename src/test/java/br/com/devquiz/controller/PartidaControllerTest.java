package br.com.devquiz.controller;

import br.com.devquiz.dto.RespostaRegistradaResponse;
import br.com.devquiz.dto.PartidaResponse;
import br.com.devquiz.dto.PartidaPerguntaResponse;
import br.com.devquiz.dto.NivelDificuldadeResponse;
import br.com.devquiz.entity.enums.NivelDificuldadeTipo;
import br.com.devquiz.dto.ResultadoRespostaResponse;
import br.com.devquiz.entity.enums.StatusPartida;
import br.com.devquiz.service.PartidaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PartidaController.class)
@Import(CorsMvcTestConfig.class)
class PartidaControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean PartidaService partidaService;


    private PartidaResponse partidaResponse() {
        return new PartidaResponse(10L, "TRADICIONAL", StatusPartida.EM_ANDAMENTO,
                new NivelDificuldadeResponse(2L, "Médio", NivelDificuldadeTipo.MEDIO,
                        new BigDecimal("20.00"), null), LocalDateTime.of(2026, 12, 5, 12, 0),
                null, BigDecimal.ZERO, 0, 0, List.<PartidaPerguntaResponse>of());
    }

    @Test
    void iniciarRetorna201ELocation() throws Exception {
        when(partidaService.iniciar(any())).thenReturn(partidaResponse());
        mvc.perform(post("/api/partidas")
                        .contentType("application/json")
                        .content("{\"modo\":\"TRADICIONAL\",\"usuarioId\":1,\"nivelDificuldadeId\":2,"
                                + "\"parametros\":{\"categoriaId\":3,\"quantidadePerguntas\":5}}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/partidas/10"))
                .andExpect(jsonPath("$.modo").value("TRADICIONAL"));
    }


    @Test
    void iniciarSemModoRetorna400ESemInvocarServico() throws Exception {
        mvc.perform(post("/api/partidas")
                        .contentType("application/json")
                        .content("{\"usuarioId\":1,\"nivelDificuldadeId\":2,"
                                + "\"parametros\":{\"categoriaId\":3}}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(partidaService);
    }

    @Test
    void consultarPartidaRetorna200() throws Exception {
        when(partidaService.detalhar(10L)).thenReturn(partidaResponse());
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/partidas/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void finalizarPartidaRetorna200() throws Exception {
        when(partidaService.finalizar(10L)).thenReturn(partidaResponse());
        mvc.perform(post("/api/partidas/10/finalizar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void responderRetorna201EContratoDeResposta() throws Exception {
        when(partidaService.responder(eq(10L), eq(20L), any())).thenReturn(
                new RespostaRegistradaResponse(
                        new ResultadoRespostaResponse(20L, 100L, true, new BigDecimal("20.00"), 100L,
                                LocalDateTime.of(2026, 12, 5, 12, 0)),
                        new BigDecimal("20.00"), 1, 1, true, StatusPartida.FINALIZADA));

        mvc.perform(post("/api/partidas/10/perguntas/20/resposta")
                        .contentType("application/json").content("{\"alternativaId\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.resultado.correta").value(true))
                .andExpect(jsonPath("$.pontuacaoTotal").value(20.0))
                .andExpect(jsonPath("$.partidaFinalizada").value(true));
    }

    @Test
    void responderSemAlternativaRetorna400() throws Exception {
        mvc.perform(post("/api/partidas/10/perguntas/20/resposta")
                        .contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(partidaService);
    }
}
