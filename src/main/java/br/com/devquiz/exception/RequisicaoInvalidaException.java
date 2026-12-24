package br.com.devquiz.exception;

/**
 * Requisicao incompleta ou incoerente com o modo de jogo informado (ex.: campo obrigatorio de um
 * modo ausente). Mapeada para HTTP 400.
 */
public class RequisicaoInvalidaException extends RuntimeException {
    public RequisicaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}
