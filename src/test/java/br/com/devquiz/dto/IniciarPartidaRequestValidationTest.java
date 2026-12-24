package br.com.devquiz.dto;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class IniciarPartidaRequestValidationTest {

    private static Validator validator;
    private static jakarta.validation.ValidatorFactory factory;

    @BeforeAll
    static void criarValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fecharValidator() {
        factory.close();
    }

    @Test
    void modoAusenteViolaContrato() {
        IniciarPartidaRequest request = new IniciarPartidaRequest(null, 1L, 2L,
                new ParametrosTradicionalRequest(7L, 10));
        assertTrue(validator.validate(request).stream()
                .anyMatch(erro -> erro.getPropertyPath().toString().equals("modo")));
    }

    @Test
    void parametrosAusentesViolamContrato() {
        IniciarPartidaRequest request = new IniciarPartidaRequest(null, 1L, 2L, null);
        assertTrue(validator.validate(request).stream()
                .anyMatch(erro -> erro.getPropertyPath().toString().equals("parametros")));
    }

    @Test
    void quantidadeMenorQueUmViolaContrato() {
        IniciarPartidaRequest request = new IniciarPartidaRequest(null, 1L, 2L,
                new ParametrosTradicionalRequest(7L, 0));
        assertTrue(validator.validate(request).stream()
                .anyMatch(erro -> erro.getPropertyPath().toString().equals("parametros.quantidadePerguntas")));
    }
}
