package br.com.devquiz.controller;

import br.com.devquiz.dto.DesempenhoResponse;
import br.com.devquiz.dto.PaginaResponse;
import br.com.devquiz.dto.PartidaResumoResponse;
import br.com.devquiz.service.DesempenhoService;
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

@WebMvcTest(UsuarioPartidaController.class)
@Import(CorsMvcTestConfig.class)
class UsuarioPartidaControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean DesempenhoService desempenhoService;


    @Test
    void consultaHistoricoComPaginacaoPadrao() throws Exception {
        when(desempenhoService.historico(7L, 0, 10)).thenReturn(
                new PaginaResponse<PartidaResumoResponse>(List.of(), 0, 10, 0, 0));
        mvc.perform(get("/api/usuarios/7/partidas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(10));
    }

    @Test
    void consultaDesempenhoRetorna200() throws Exception {
        when(desempenhoService.desempenho(7L)).thenReturn(new DesempenhoResponse(7L, List.of()));
        mvc.perform(get("/api/usuarios/7/desempenho"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.usuarioId").value(7))
                .andExpect(jsonPath("$.itens").isArray());
    }
}
