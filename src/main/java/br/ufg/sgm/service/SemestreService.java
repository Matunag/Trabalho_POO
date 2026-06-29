package br.ufg.sgm.service;

import br.ufg.sgm.dao.CursoDAO;
import br.ufg.sgm.dao.GradeCurricularDAO;
import br.ufg.sgm.dao.SemestreDAO;
import br.ufg.sgm.dao.TurmaDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.Semestre;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Serviço de Semestre — implementa RF02. */
public class SemestreService {

    private final SemestreDAO        semestreDAO = new SemestreDAO();
    private final CursoDAO           cursoDAO    = new CursoDAO();
    private final TurmaDAO           turmaDAO    = new TurmaDAO();
    private final GradeCurricularDAO gradeDAO    = new GradeCurricularDAO();

    public void cadastrarSemestre(Semestre s, long cursoId) {
        validar(s);
        try {
            if (cursoDAO.findById(cursoId).isEmpty())
                throw new EntidadeNaoEncontradaException("Curso", cursoId);
            s.setCursoId(cursoId);
            semestreDAO.save(s);
        } catch (SQLException e) {
            throw new SgmException("Erro ao cadastrar semestre.", e);
        }
    }

    public void editarSemestre(Semestre s) {
        validar(s);
        try {
            buscarPorId(s.getId());
            semestreDAO.update(s);
        } catch (SQLException e) {
            throw new SgmException("Erro ao editar semestre.", e);
        }
    }

    public void excluirSemestre(long semestreId) {
        try {
            buscarPorId(semestreId);
            if (!turmaDAO.findBySemestre(semestreId).isEmpty())
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: o semestre possui turmas vinculadas.");
            gradeDAO.deleteAllBySemestre(semestreId);
            semestreDAO.delete(semestreId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao excluir semestre.", e);
        }
    }

    public List<Semestre> listarPorCurso(long cursoId) {
        try {
            return semestreDAO.findByCurso(cursoId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar semestres.", e);
        }
    }

    public Semestre buscarPorId(long id) {
        try {
            return semestreDAO.findById(id)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Semestre", id));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar semestre.", e);
        }
    }

    private void validar(Semestre s) {
        List<String> erros = new ArrayList<>();
        if (s.getNumero() <= 0)  erros.add("Número do semestre deve ser positivo.");
        if (s.getAno() < 2000)   erros.add("Ano inválido.");
        if (s.getPeriodo() == null) erros.add("Período é obrigatório.");
        if (!erros.isEmpty()) throw new DadoInvalidoException(String.join(" | ", erros));
    }
}
