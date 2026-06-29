package br.ufg.sgm.exception;

/**
 * Lançada quando uma operação viola a integridade referencial dos dados
 * (ex.: excluir um Curso que possui Alunos ou Semestres vinculados — RNF05).
 */
public class ViolacaoIntegridadeException extends SgmException {

    public ViolacaoIntegridadeException(String mensagem) {
        super(mensagem);
    }
}
