package br.com.devquiz.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaginacaoTest {

    @Test
    void normalizaPaginaETamanhoParaChaveDoCache() {
        assertEquals("0:50", Paginacao.chaveCache(-1, 1000));
        assertEquals("0:50", Paginacao.chaveCache(0, 50));
        assertEquals("0:1", Paginacao.chaveCache(-10, 0));
        assertEquals("2:20", Paginacao.chaveCache(2, 20));
    }
}
