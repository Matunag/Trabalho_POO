package br.ufg.sgm.service;

import br.ufg.sgm.dao.ProfessorDAO;
import br.ufg.sgm.dao.TurmaDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.pessoa.Professor;
import br.ufg.sgm.util.ValidadorCPF;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Serviço de Professor — implementa RF06. */
public class ProfessorService {

    private final ProfessorDAO professorDAO = new ProfessorDAO();
    private final TurmaDAO     turmaDAO     = new TurmaDAO();

    public void cadastrarProfessor(Professor p) {
        validar(p);
        try {
            if (professorDAO.findByMatricula(p.getMatricula()).isPresent())
                throw new ViolacaoIntegridadeException(
                        "Já existe um professor com a matrícula '" + p.getMatricula() + "'.");
            professorDAO.save(p);
        } catch (SQLException e) {
            throw new SgmException("Erro ao cadastrar professor.", e);
        }
    }

    public void editarProfessor(Professor p) {
        validar(p);
        try {
            buscarPorId(p.getId());
            professorDAO.update(p);
        } catch (SQLException e) {
            throw new SgmException("Erro ao editar professor.", e);
        }
    }

    public void excluirProfessor(long professorId) {
        try {
            buscarPorId(professorId);
            if (!turmaDAO.findByProfessor(professorId).isEmpty())
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: o professor possui turmas vinculadas.");
            professorDAO.delete(professorId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao excluir professor.", e);
        }
    }

    public List<Professor> listarProfessores() {
        try {
            return professorDAO.findAll();
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar professores.", e);
        }
    }

    public Professor buscarPorId(long id) {
        try {
            return professorDAO.findById(id)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Professor", id));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar professor.", e);
        }
    }

    private void validar(Professor p) {
        List<String> erros = new ArrayList<>();
        if (p.getNome() == null || p.getNome().isBlank())         erros.add("Nome é obrigatório.");
        if (!ValidadorCPF.validar(p.getCpf()))                    erros.add("CPF inválido.");
        if (p.getMatricula() == null || p.getMatricula().isBlank()) erros.add("Matrícula é obrigatória.");
        if (p.getTitulacao() == null)                              erros.add("Titulação é obrigatória.");
        if (!erros.isEmpty()) throw new DadoInvalidoException(String.join(" | ", erros));
    }
}
