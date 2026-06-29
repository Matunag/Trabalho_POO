package br.ufg.sgm.dto;

import java.util.List;

/**
 * DTO raiz do relatório de grade curricular completa de um Curso (RF15).
 */
public class RelatorioGradeCurricularDTO {

    private final String                 nomeCurso;
    private final List<SemestreGradeDTO> semestres;

    public RelatorioGradeCurricularDTO(String nomeCurso, List<SemestreGradeDTO> semestres) {
        this.nomeCurso = nomeCurso;
        this.semestres = semestres;
    }

    public String                 getNomeCurso() { return nomeCurso; }
    public List<SemestreGradeDTO> getSemestres() { return semestres; }
}
