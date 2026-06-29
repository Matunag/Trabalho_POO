package br.ufg.sgm.exception;

/**
 * Lançada quando um aluno tenta se matricular em uma turma sem vagas disponíveis.
 */
public class TurmaSemVagaException extends SgmException {

    public TurmaSemVagaException(String codigoTurma) {
        super("A turma '" + codigoTurma + "' não possui vagas disponíveis.");
    }
}
