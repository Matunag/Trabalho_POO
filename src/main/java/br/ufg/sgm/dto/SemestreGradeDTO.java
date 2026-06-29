package br.ufg.sgm.dto;

import java.util.List;

/**
 * DTO que representa um semestre dentro do relatório de grade curricular.
 */
public class SemestreGradeDTO {

    private final int                     numeroSemestre;
    private final List<DisciplinaGradeDTO> disciplinas;

    public SemestreGradeDTO(int numeroSemestre, List<DisciplinaGradeDTO> disciplinas) {
        this.numeroSemestre = numeroSemestre;
        this.disciplinas    = disciplinas;
    }

    public int                      getNumeroSemestre() { return numeroSemestre; }
    public List<DisciplinaGradeDTO> getDisciplinas()    { return disciplinas;    }
}
