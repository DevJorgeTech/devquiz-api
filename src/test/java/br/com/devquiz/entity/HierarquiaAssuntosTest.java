package br.com.devquiz.entity;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HierarquiaAssuntosTest {

    @Test
    void assuntoExigeCategoria() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var assunto = new Assunto();
            assertFalse(validator.validateProperty(assunto, "categoria").isEmpty());
            assunto.setCategoria(new Categoria());
            assertTrue(validator.validateProperty(assunto, "categoria").isEmpty());
        }
    }

    @Test
    void perguntaExigeUmAssunto() {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var pergunta = new Pergunta();
            assertFalse(validator.validateProperty(pergunta, "assunto").isEmpty());
            pergunta.setAssunto(new Assunto());
            assertTrue(validator.validateProperty(pergunta, "assunto").isEmpty());
        }
    }
}
