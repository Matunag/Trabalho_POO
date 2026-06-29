package br.ufg.sgm.service;

import br.ufg.sgm.dao.DisciplinaDAO;
import br.ufg.sgm.dao.GradeCurricularDAO;
import br.ufg.sgm.dao.TurmaDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.Disciplina;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Serviço de Disciplina — implementa RF03 e RF04. */
public class DisciplinaService {

    private final DisciplinaDAO      disciplinaDAO = new DisciplinaDAO();
    private final GradeCurricularDAO gradeDAO      = new GradeCurricularDAO();
    private final TurmaDAO           turmaDAO      = new TurmaDAO();

    public void cadastrarDisciplina(Disciplina d) {
        validar(d);
        try {
            if (disciplinaDAO.findByCodigo(d.getCodigo()).isPresent())
                throw new ViolacaoIntegridadeException(
                        "Já existe uma disciplina com o código '" + d.getCodigo() + "'.");
            disciplinaDAO.save(d);
        } catch (SQLException e) {
            throw new SgmException("Erro ao cadastrar disciplina.", e);
        }
    }

    public void editarDisciplina(Disciplina d) {
        validar(d);
        try {
            buscarPorId(d.getId());
            disciplinaDAO.update(d);
        } catch (SQLException e) {
            throw new SgmException("Erro ao editar disciplina.", e);
        }
    }

    public void excluirDisciplina(long disciplinaId) {
        try {
            buscarPorId(disciplinaId);
            if (disciplinaDAO.temPreRequisitos(disciplinaId))
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: a disciplina possui pré-requisitos definidos. Remova-os primeiro.");
            if (disciplinaDAO.isPrerequisitoDe(disciplinaId))
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: a disciplina é pré-requisito de outra(s) disciplina(s).");
            if (gradeDAO.existePorDisciplina(disciplinaId))
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: a disciplina está vinculada a uma grade curricular.");
            if (turmaDAO.existePorDisciplina(disciplinaId))
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: a disciplina possui turmas cadastradas.");
            disciplinaDAO.delete(disciplinaId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao excluir disciplina.", e);
        }
    }

    public List<Disciplina> listarDisciplinas() {
        try {
            return disciplinaDAO.findAll();
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar disciplinas.", e);
        }
    }

    public Disciplina buscarPorId(long id) {
        try {
            return disciplinaDAO.findById(id)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Disciplina", id));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar disciplina.", e);
        }
    }

    /** RF04 — adiciona relação de pré-requisito entre disciplinas, com detecção de ciclo. */
    public void adicionarPreRequisito(long disciplinaId, long preRequisitoId) {
        if (disciplinaId == preRequisitoId)
            throw new DadoInvalidoException("Uma disciplina não pode ser pré-requisito de si mesma.");
        try {
            buscarPorId(disciplinaId);
            buscarPorId(preRequisitoId);
            // Detecta ciclo: se disciplinaId já é (transitivamente) pré-requisito de preRequisitoId,
            // adicionar a relação inversa criaria um ciclo.
            if (disciplinaDAO.existeCaminhoPreRequisito(preRequisitoId, disciplinaId))
                throw new ViolacaoIntegridadeException(
                        "Dependência circular: adicionar este pré-requisito criaria um ciclo "
                        + "(A exige B exige ... exige A).");
            disciplinaDAO.addPreRequisito(disciplinaId, preRequisitoId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao adicionar pré-requisito.", e);
        }
    }

    /** RF04 — remove relação de pré-requisito. */
    public void removerPreRequisito(long disciplinaId, long preRequisitoId) {
        try {
            disciplinaDAO.removePreRequisito(disciplinaId, preRequisitoId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao remover pré-requisito.", e);
        }
    }

    public List<Disciplina> listarPreRequisitos(long disciplinaId) {
        try {
            return disciplinaDAO.findPreRequisitos(disciplinaId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar pré-requisitos.", e);
        }
    }

    private void validar(Disciplina d) {
        List<String> erros = new ArrayList<>();
        if (d.getCodigo() == null || d.getCodigo().isBlank()) erros.add("Código é obrigatório.");
        if (d.getNome() == null || d.getNome().isBlank())     erros.add("Nome é obrigatório.");
        if (d.getChTeorica() < 0)   erros.add("CH teórica não pode ser negativa.");
        if (d.getChPratica() < 0)   erros.add("CH prática não pode ser negativa.");
        if (d.getChDistancia() < 0) erros.add("CH a distância não pode ser negativa.");
        if (d.getChTotal() <= 0)    erros.add("Carga horária total deve ser maior que zero.");
        if (!erros.isEmpty()) throw new DadoInvalidoException(String.join(" | ", erros));
    }
}
