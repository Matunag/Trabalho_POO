package br.ufg.sgm.exception;

/**
 * Lançada quando uma entidade buscada por ID ou código não é encontrada no banco.
 */
public class EntidadeNaoEncontradaException extends SgmException {

    public EntidadeNaoEncontradaException(String tipo, Object identificador) {
        super(tipo + " com identificador '" + identificador + "' não encontrado(a).");
    }
}
