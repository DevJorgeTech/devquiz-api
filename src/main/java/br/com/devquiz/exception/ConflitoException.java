package br.com.devquiz.exception;

/** Operacao incompativel com o estado atual do recurso. Mapeada para HTTP 409. */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
