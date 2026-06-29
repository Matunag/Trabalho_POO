package br.ufg.sgm.exception;

/**
 * Lançada quando dados de entrada não passam na validação de negócio
 * (ex.: CPF inválido, carga horária negativa, código duplicado).
 */
public class DadoInvalidoException extends SgmException {

    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
