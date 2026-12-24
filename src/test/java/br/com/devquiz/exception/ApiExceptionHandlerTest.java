package br.com.devquiz.exception;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.junit.jupiter.api.Assertions.*;

class ApiExceptionHandlerTest {
    private final ApiExceptionHandler handler = new ApiExceptionHandler();

    @Test void requisicaoInvalidaEhMapeadaPara400() {
        assertEquals(400, handler.requisicaoInvalida(new RequisicaoInvalidaException("inválida")).getStatus());
    }
    @Test void recursoNaoEncontradoEhMapeadoPara404() {
        assertEquals(404, handler.naoEncontrado(new RecursoNaoEncontradoException("não encontrado")).getStatus());
    }
    @Test void regraDeNegocioEhMapeadaPara422() {
        assertEquals(422, handler.regraNegocio(new RegraNegocioException("regra violada")).getStatus());
    }
    @Test void conflitoEhMapeadoPara409() {
        assertEquals(409, handler.conflito(new ConflitoException("conflito")).getStatus());
    }
    @Test void integridadeDeDadosEhMapeadaPara409SemExporDetalhes() {
        ProblemDetail problema = handler.integridade(new DataIntegrityViolationException("constraint interna"));
        assertEquals(409, problema.getStatus());
        assertFalse(problema.getDetail().contains("constraint interna"));
    }
    @Test void erroInesperadoRetornaMensagemGenericaEIdentificadorDeCorrelacao() {
        ProblemDetail problema = handler.erroInterno(new IllegalStateException("detalhe interno sensível"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), problema.getStatus());
        assertEquals("Ocorreu um erro interno. Informe o identificador ao suporte.", problema.getDetail());
        assertNotNull(problema.getProperties().get("correlationId"));
        assertTrue(problema.getProperties().get("correlationId").toString().length() > 10);
        assertFalse(problema.getDetail().contains("detalhe interno sensível"));
    }
}
