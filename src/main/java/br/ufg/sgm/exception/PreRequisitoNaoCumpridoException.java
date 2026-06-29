package br.ufg.sgm.exception;

import java.util.List;

/**
 * Lançada quando um aluno tenta se matricular em uma turma sem ter cumprido
 * todos os pré-requisitos da disciplina (RF09).
 */
public class PreRequisitoNaoCumpridoException extends SgmException {

    /** Códigos das disciplinas pré-requisito pendentes. */
    private final List<String> disciplinasPendentes;

    public PreRequisitoNaoCumpridoException(List<String> disciplinasPendentes) {
        super("Pré-requisitos não cumpridos: " + String.join(", ", disciplinasPendentes));
        this.disciplinasPendentes = disciplinasPendentes;
    }

    /** @return lista com os códigos das disciplinas pré-requisito pendentes */
    public List<String> getDisciplinasPendentes() {
        return disciplinasPendentes;
    }
}
