package br.com.devquiz.dto;

import java.math.BigDecimal;

/** Resultado bruto da consulta agregada de desempenho. */
public record DesempenhoProjecao(Long categoriaId, String categoria, String nivelDificuldade,
                                 Long respondidas, Long acertos, BigDecimal pontos) {
}
