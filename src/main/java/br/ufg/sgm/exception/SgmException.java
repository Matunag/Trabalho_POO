package br.ufg.sgm.exception;

/**
 * Exceção base do SGM (item M).
 * Todas as exceções de negócio do sistema herdam desta classe,
 * permitindo tratamento centralizado na camada de UI.
 */
public class SgmException extends RuntimeException {

    public SgmException(String mensagem) {
        super(mensagem);
    }

    public SgmException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
