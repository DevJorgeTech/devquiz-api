package br.com.devquiz.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Regras comuns de paginacao: tamanho de pagina limitado para proteger o banco e a API,
 * independentemente do valor enviado pelo cliente.
 */
public final class Paginacao {

    static final int TAMANHO_MAXIMO = 50;

    private Paginacao() {
    }

    /** Chave canonica: argumentos diferentes que resultam na mesma pagina compartilham cache. */
    public static String chaveCache(int pagina, int tamanho) {
        int paginaNormalizada = Math.max(pagina, 0);
        int tamanhoNormalizado = Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO);
        return paginaNormalizada + ":" + tamanhoNormalizado;
    }

    static Pageable de(int pagina, int tamanho, Sort ordenacao) {
        return PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanho, 1), TAMANHO_MAXIMO), ordenacao);
    }

    static Pageable de(int pagina, int tamanho) {
        return de(pagina, tamanho, Sort.unsorted());
    }
}