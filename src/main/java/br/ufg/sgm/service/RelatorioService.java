package br.ufg.sgm.service;

import br.ufg.sgm.dao.*;
import br.ufg.sgm.dto.*;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.*;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Serviço de relatórios — implementa RF12, RF13 e RF15. */
public class RelatorioService {

    private final CursoDAO           cursoDAO    = new CursoDAO();
    private final SemestreDAO        semestreDAO = new SemestreDAO();
    private final GradeCurricularDAO gradeDAO    = new GradeCurricularDAO();
    private final DisciplinaDAO      discDAO     = new DisciplinaDAO();

    /**
     * RF15 — gera o relatório completo da grade curricular de um curso.
     *
     * @param cursoId ID do curso
     * @return DTO com a grade organizada por semestre
     */
    public RelatorioGradeCurricularDTO gerarGradeCurricular(long cursoId) {
        try {
            Curso curso = cursoDAO.findById(cursoId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Curso", cursoId));

            List<Semestre> semestres = semestreDAO.findByCurso(cursoId);
            List<SemestreGradeDTO> semestresDTO = new ArrayList<>();

            for (Semestre s : semestres) {
                List<GradeCurricular> entradas = gradeDAO.findBySemestre(s.getId());
                List<DisciplinaGradeDTO> disciplinasDTO = new ArrayList<>();

                for (GradeCurricular g : entradas) {
                    Disciplina d = discDAO.findById(g.getDisciplinaId()).orElse(null);
                    if (d == null) continue;

                    List<Disciplina> preReqs = discDAO.findPreRequisitos(d.getId());
                    List<String> nomePreReqs = preReqs.stream()
                            .map(p -> p.getCodigo() + " – " + p.getNome())
                            .toList();

                    disciplinasDTO.add(new DisciplinaGradeDTO(
                            d.getCodigo(), d.getNome(), d.getChTotal(),
                            g.isObrigatoria(), nomePreReqs));
                }
                semestresDTO.add(new SemestreGradeDTO(s.getNumero(), disciplinasDTO));
            }
            return new RelatorioGradeCurricularDTO(curso.getNome(), semestresDTO);
        } catch (SQLException e) {
            throw new SgmException("Erro ao gerar grade curricular.", e);
        }
    }

    /**
     * RF12 / RF13 — calcula a carga horária detalhada para cada semestre de um curso.
     *
     * @param cursoId ID do curso
     * @return lista de DTOs, um por semestre
     */
    public List<RelatorioCargaHorariaDTO> calcularCargaHorariaPorSemestre(long cursoId) {
        try {
            List<Semestre> semestres = semestreDAO.findByCurso(cursoId);
            List<RelatorioCargaHorariaDTO> resultado = new ArrayList<>();

            for (Semestre s : semestres) {
                List<GradeCurricular> entradas = gradeDAO.findBySemestre(s.getId());
                int teo = 0, prat = 0, dist = 0;
                for (GradeCurricular g : entradas) {
                    Disciplina d = discDAO.findById(g.getDisciplinaId()).orElse(null);
                    if (d != null) {
                        teo  += d.getChTeorica();
                        prat += d.getChPratica();
                        dist += d.getChDistancia();
                    }
                }
                resultado.add(new RelatorioCargaHorariaDTO(s.getNumero(), teo, prat, dist));
            }
            return resultado;
        } catch (SQLException e) {
            throw new SgmException("Erro ao calcular carga horária.", e);
        }
    }
}
