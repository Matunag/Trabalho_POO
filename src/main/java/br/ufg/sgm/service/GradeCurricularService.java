package br.ufg.sgm.service;

import br.ufg.sgm.dao.DisciplinaDAO;
import br.ufg.sgm.dao.GradeCurricularDAO;
import br.ufg.sgm.dao.SemestreDAO;
import br.ufg.sgm.dto.RelatorioCargaHorariaDTO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.Disciplina;
import br.ufg.sgm.model.academico.GradeCurricular;
import br.ufg.sgm.model.academico.Semestre;

import java.sql.SQLException;
import java.util.List;

/** Serviço de Grade Curricular — implementa RF05, RF11, RF12, RF13. */
public class GradeCurricularService {

    private final GradeCurricularDAO gradeDAO      = new GradeCurricularDAO();
    private final SemestreDAO        semestreDAO   = new SemestreDAO();
    private final DisciplinaDAO      disciplinaDAO = new DisciplinaDAO();

    /** RF05 — vincula uma disciplina a um semestre, compondo a grade. */
    public void vincularDisciplina(long semestreId, long disciplinaId, boolean obrigatoria) {
        try {
            if (semestreDAO.findById(semestreId).isEmpty())
                throw new EntidadeNaoEncontradaException("Semestre", semestreId);
            if (disciplinaDAO.findById(disciplinaId).isEmpty())
                throw new EntidadeNaoEncontradaException("Disciplina", disciplinaId);

            boolean jaVinculada = gradeDAO.findBySemestre(semestreId).stream()
                    .anyMatch(g -> g.getDisciplinaId() == disciplinaId);
            if (jaVinculada)
                throw new ViolacaoIntegridadeException("Disciplina já vinculada a este semestre.");

            GradeCurricular grade = new GradeCurricular(semestreId, disciplinaId, obrigatoria);
            gradeDAO.save(grade);
        } catch (SQLException e) {
            throw new SgmException("Erro ao vincular disciplina à grade.", e);
        }
    }

    /** RF05 — remove o vínculo de uma disciplina da grade. */
    public void desvincularDisciplina(long gradeCurricularId) {
        try {
            if (gradeDAO.findById(gradeCurricularId).isEmpty())
                throw new EntidadeNaoEncontradaException("GradeCurricular", gradeCurricularId);
            gradeDAO.delete(gradeCurricularId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao desvincular disciplina da grade.", e);
        }
    }

    /** RF11 — lista as entradas da grade de um semestre. */
    public List<GradeCurricular> listarDisciplinasPorSemestre(long semestreId) {
        try {
            return gradeDAO.findBySemestre(semestreId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar grade.", e);
        }
    }

    /** RF12 / RF13 — calcula carga horária detalhada de um semestre. */
    public RelatorioCargaHorariaDTO calcularCargaHoraria(long semestreId) {
        try {
            Semestre semestre = semestreDAO.findById(semestreId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Semestre", semestreId));

            List<GradeCurricular> grade = gradeDAO.findBySemestre(semestreId);
            int teo = 0, prat = 0, dist = 0;

            for (GradeCurricular g : grade) {
                Disciplina d = disciplinaDAO.findById(g.getDisciplinaId()).orElse(null);
                if (d != null) {
                    teo  += d.getChTeorica();
                    prat += d.getChPratica();
                    dist += d.getChDistancia();
                }
            }
            return new RelatorioCargaHorariaDTO(semestre.getNumero(), teo, prat, dist);
        } catch (SQLException e) {
            throw new SgmException("Erro ao calcular carga horária.", e);
        }
    }
}
