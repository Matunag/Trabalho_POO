package br.ufg.sgm.service;

import br.ufg.sgm.dao.MatriculaDAO;
import br.ufg.sgm.dao.TurmaDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.Turma;
import br.ufg.sgm.model.enums.StatusTurmaEnum;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Serviço de Turma — implementa RF08 e RF14. */
public class TurmaService {

    private final TurmaDAO     turmaDAO     = new TurmaDAO();
    private final MatriculaDAO matriculaDAO = new MatriculaDAO();

    /** RF08 — abre uma nova turma. */
    public void abrirTurma(Turma t) {
        validar(t);
        try {
            if (turmaDAO.findByCodigo(t.getCodigo()).isPresent())
                throw new ViolacaoIntegridadeException(
                        "Já existe uma turma com o código '" + t.getCodigo() + "'.");
            turmaDAO.save(t);
        } catch (SQLException e) {
            throw new SgmException("Erro ao abrir turma.", e);
        }
    }

    /** Fecha uma turma (muda status para FECHADA). */
    public void fecharTurma(long turmaId) {
        try {
            Turma t = buscarPorId(turmaId);
            t.setStatus(StatusTurmaEnum.FECHADA);
            turmaDAO.update(t);
        } catch (SQLException e) {
            throw new SgmException("Erro ao fechar turma.", e);
        }
    }

    public List<Turma> listarTurmasPorStatus(StatusTurmaEnum status) {
        try {
            return turmaDAO.findByStatus(status);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar turmas por status.", e);
        }
    }

    /** RF14 — lista as turmas de um professor. */
    public List<Turma> listarTurmasPorProfessor(long professorId) {
        try {
            return turmaDAO.findByProfessor(professorId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar turmas do professor.", e);
        }
    }

    public List<Turma> listarTurmasPorSemestre(long semestreId) {
        try {
            return turmaDAO.findBySemestre(semestreId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar turmas do semestre.", e);
        }
    }

    /** Conta as matrículas ativas em uma turma (usado para checar vagas). */
    public int contarMatriculasAtivas(long turmaId) {
        try {
            return matriculaDAO.contarAtivasPorTurma(turmaId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao contar matrículas ativas.", e);
        }
    }

    public Turma buscarPorId(long id) {
        try {
            return turmaDAO.findById(id)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Turma", id));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar turma.", e);
        }
    }

    public List<Turma> listarTodas() {
        try {
            return turmaDAO.findAll();
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar turmas.", e);
        }
    }

    private void validar(Turma t) {
        List<String> erros = new ArrayList<>();
        if (t.getCodigo() == null || t.getCodigo().isBlank()) erros.add("Código é obrigatório.");
        if (t.getVagas() <= 0)    erros.add("Número de vagas deve ser positivo.");
        if (t.getDisciplinaId() <= 0) erros.add("Disciplina é obrigatória.");
        if (t.getSemestreId() <= 0)   erros.add("Semestre é obrigatório.");
        if (t.getProfessorId() <= 0)  erros.add("Professor é obrigatório.");
        if (!erros.isEmpty()) throw new DadoInvalidoException(String.join(" | ", erros));
    }
}
