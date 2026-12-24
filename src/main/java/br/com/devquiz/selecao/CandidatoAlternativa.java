package br.com.devquiz.selecao;

import java.math.BigDecimal;

/**
 * Visao minima de uma alternativa para fins de selecao. Mantem o mecanismo de selecao
 * desacoplado das entidades de cadastro (ARQ005).
 */
public record CandidatoAlternativa(Long alternativaId, BigDecimal compatibilidade, BigDecimal dificuldade) {
}
