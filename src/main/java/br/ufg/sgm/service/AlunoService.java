package br.ufg.sgm.service;

import br.ufg.sgm.dao.AlunoDAO;
import br.ufg.sgm.dao.MatriculaDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.pessoa.Aluno;
import br.ufg.sgm.util.ValidadorCPF;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Serviço de Aluno — implementa RF07. */
public class AlunoService {

    private final AlunoDAO     alunoDAO     = new AlunoDAO();
    private final MatriculaDAO matriculaDAO = new MatriculaDAO();

    public void cadastrarAluno(Aluno a) {
        validar(a);
        try {
            if (alunoDAO.findByMatricula(a.getMatricula()).isPresent())
                throw new ViolacaoIntegridadeException(
                        "Já existe um aluno com a matrícula '" + a.getMatricula() + "'.");
            alunoDAO.save(a);
        } catch (SQLException e) {
            throw new SgmException("Erro ao cadastrar aluno.", e);
        }
    }

    public void editarAluno(Aluno a) {
        validar(a);
        try {
            buscarPorId(a.getId());
            alunoDAO.update(a);
        } catch (SQLException e) {
            throw new SgmException("Erro ao editar aluno.", e);
        }
    }

    public void excluirAluno(long alunoId) {
        try {
            buscarPorId(alunoId);
            long ativas = matriculaDAO.findByAluno(alunoId).stream()
                    .filter(m -> m.getStatus().name().equals("ATIVA")).count();
            if (ativas > 0)
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: o aluno possui " + ativas + " matrícula(s) ativa(s).");
            alunoDAO.delete(alunoId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao excluir aluno.", e);
        }
    }

    public List<Aluno> listarAlunos() {
        try {
            return alunoDAO.findAll();
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar alunos.", e);
        }
    }

    public Aluno buscarPorId(long id) {
        try {
            return alunoDAO.findById(id)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Aluno", id));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar aluno.", e);
        }
    }

    private void validar(Aluno a) {
        List<String> erros = new ArrayList<>();
        if (a.getNome() == null || a.getNome().isBlank())           erros.add("Nome é obrigatório.");
        if (!ValidadorCPF.validar(a.getCpf()))                      erros.add("CPF inválido.");
        if (a.getMatricula() == null || a.getMatricula().isBlank()) erros.add("Matrícula é obrigatória.");
        if (a.getPeriodoAtual() <= 0)                               erros.add("Período atual deve ser positivo.");
        if (a.getCursoId() <= 0)                                    erros.add("Curso é obrigatório.");
        if (!erros.isEmpty()) throw new DadoInvalidoException(String.join(" | ", erros));
    }
}
