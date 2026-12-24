package br.com.devquiz.exception;

/** Violacao de regra de negocio. Mapeada para HTTP 422. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
