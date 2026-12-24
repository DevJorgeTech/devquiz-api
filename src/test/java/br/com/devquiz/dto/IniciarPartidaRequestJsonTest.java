package br.com.devquiz.dto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;
import org.springframework.boot.test.json.JacksonTester;

import tools.jackson.core.JacksonException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

@JsonTest
class IniciarPartidaRequestJsonTest {

    @Autowired
    private JacksonTester<IniciarPartidaRequest> json;

    @Test
    void desserializaParametrosTradicionaisQuandoModoEstaInformado() throws Exception {
        IniciarPartidaRequest request = json.parseObject("""
                {
                  "modo": "TRADICIONAL",
                  "usuarioId": 1,
                  "nivelDificuldadeId": 2,
                  "parametros": { "categoriaId": 7, "quantidadePerguntas": 10 }
                }
                """);

        assertEquals("TRADICIONAL", request.modo().name());
        ParametrosTradicionalRequest parametros = assertInstanceOf(
                ParametrosTradicionalRequest.class, request.parametros());
        assertEquals(7L, parametros.categoriaId());
        assertEquals(10, parametros.quantidadePerguntas());
    }

    @Test
    void rejeitaRequisicaoQuandoModoEstaAusente() {
        assertThrows(JacksonException.class, () -> json.parseObject("""
                {
                  "usuarioId": 1,
                  "nivelDificuldadeId": 2,
                  "parametros": { "categoriaId": 7 }
                }
                """));
    }

    @Test
    void rejeitaRequisicaoQuandoModoEstaNulo() {
        assertThrows(JacksonException.class, () -> json.parseObject("""
                {
                  "modo": null,
                  "usuarioId": 1,
                  "nivelDificuldadeId": 2,
                  "parametros": { "categoriaId": 7 }
                }
                """));
    }

    @Test
    void rejeitaModoDesconhecido() {
        assertThrows(JacksonException.class, () -> json.parseObject("""
                {
                  "modo": "INEXISTENTE",
                  "usuarioId": 1,
                  "nivelDificuldadeId": 2,
                  "parametros": { "categoriaId": 7 }
                }
                """));
    }

    @Test
    void corpoPlanoLegadoNaoEInterpretadoComoParametros() {
        try {
            IniciarPartidaRequest request = json.parseObject("""
                    {
                      "modo": "TRADICIONAL",
                      "usuarioId": 1,
                      "nivelDificuldadeId": 2,
                      "categoriaId": 7,
                      "quantidadePerguntas": 10
                    }
                    """);
            assertNull(request.parametros());
        } catch (Exception erroDeContrato) {
            // Também é válido rejeitar os campos desconhecidos durante a desserialização (HTTP 400).
            org.junit.jupiter.api.Assertions.assertNotNull(erroDeContrato);
        }
    }
}
