package br.ufg.sgm.service;

import br.ufg.sgm.dao.AlunoDAO;
import br.ufg.sgm.dao.DisciplinaDAO;
import br.ufg.sgm.dao.MatriculaDAO;
import br.ufg.sgm.dao.TurmaDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.Disciplina;
import br.ufg.sgm.model.academico.Matricula;
import br.ufg.sgm.model.academico.Turma;
import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import br.ufg.sgm.model.enums.StatusTurmaEnum;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Serviço de Matrícula — implementa RF09 e RF10. */
public class MatriculaService {

    private final MatriculaDAO  matriculaDAO  = new MatriculaDAO();
    private final TurmaDAO      turmaDAO      = new TurmaDAO();
    private final AlunoDAO      alunoDAO      = new AlunoDAO();
    private final DisciplinaDAO disciplinaDAO = new DisciplinaDAO();

    /**
     * RF09 — realiza matrícula de um aluno em uma turma.
     * Verifica pré-requisitos e disponibilidade de vagas antes de persistir.
     *
     * @return a Matrícula criada
     * @throws PreRequisitoNaoCumpridoException se faltar pré-requisito
     * @throws TurmaSemVagaException            se a turma estiver cheia
     */
    public Matricula realizarMatricula(long alunoId, long turmaId) {
        try {
            if (alunoDAO.findById(alunoId).isEmpty())
                throw new EntidadeNaoEncontradaException("Aluno", alunoId);

            Turma turma = turmaDAO.findById(turmaId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Turma", turmaId));

            if (turma.getStatus() == StatusTurmaEnum.FECHADA)
                throw new SgmException("A turma '" + turma.getCodigo() + "' está fechada.");

            // Verificar se já está matriculado
            boolean jaMatriculado = matriculaDAO.findByAluno(alunoId).stream()
                    .anyMatch(m -> m.getTurmaId() == turmaId
                            && m.getStatus() == StatusMatriculaEnum.ATIVA);
            if (jaMatriculado)
                throw new ViolacaoIntegridadeException("Aluno já possui matrícula ativa nesta turma.");

            // Verificar pré-requisitos
            verificarPreRequisitos(alunoId, turma.getDisciplinaId());

            // Verificar vagas
            int ativas = matriculaDAO.contarAtivasPorTurma(turmaId);
            if (!turma.temVaga(ativas))
                throw new TurmaSemVagaException(turma.getCodigo());

            Matricula m = new Matricula(alunoId, turmaId);
            matriculaDAO.save(m);
            return m;
        } catch (SQLException e) {
            throw new SgmException("Erro ao realizar matrícula.", e);
        }
    }

    /**
     * RF10 — cancela uma matrícula ativa.
     *
     * @param matriculaId ID da matrícula a cancelar
     */
    public void cancelarMatricula(long matriculaId) {
        try {
            Matricula m = matriculaDAO.findById(matriculaId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Matrícula", matriculaId));
            m.cancelar();
            matriculaDAO.update(m);
        } catch (SQLException e) {
            throw new SgmException("Erro ao cancelar matrícula.", e);
        }
    }

    /**
     * RF09 (UC11) — verifica se o aluno cumpriu os pré-requisitos da disciplina.
     * Lança {@link PreRequisitoNaoCumpridoException} se algum estiver pendente.
     */
    public void verificarPreRequisitos(long alunoId, long disciplinaId) {
        try {
            List<Disciplina> preReqs = disciplinaDAO.findPreRequisitos(disciplinaId);
            if (preReqs.isEmpty()) return;

            // IDs das disciplinas em que o aluno foi aprovado
            Set<Long> aprovadas = obterDisciplinasAprovadas(alunoId);

            List<String> pendentes = new ArrayList<>();
            for (Disciplina pre : preReqs) {
                if (!aprovadas.contains(pre.getId()))
                    pendentes.add(pre.getCodigo() + " – " + pre.getNome());
            }
            if (!pendentes.isEmpty())
                throw new PreRequisitoNaoCumpridoException(pendentes);
        } catch (SQLException e) {
            throw new SgmException("Erro ao verificar pré-requisitos.", e);
        }
    }

    /** Retorna os IDs das disciplinas concluídas com aprovação pelo aluno. */
    private Set<Long> obterDisciplinasAprovadas(long alunoId) throws SQLException {
        return matriculaDAO.findConcluidas(alunoId).stream()
                .filter(m -> {
                    try { return m.isAprovado(); } catch (SgmException e) { return false; }
                })
                .map(m -> {
                    try {
                        Turma t = turmaDAO.findById(m.getTurmaId()).orElse(null);
                        return t != null ? t.getDisciplinaId() : -1L;
                    } catch (SQLException e) { return -1L; }
                })
                .filter(id -> id > 0)
                .collect(Collectors.toSet());
    }

    /** Registra nota e frequência, mudando status para CONCLUIDA. */
    public void concluirMatricula(long matriculaId, double nota, double frequencia) {
        try {
            Matricula m = matriculaDAO.findById(matriculaId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Matrícula", matriculaId));
            if (nota < 0 || nota > 10)
                throw new DadoInvalidoException("Nota deve estar entre 0 e 10.");
            if (frequencia < 0 || frequencia > 100)
                throw new DadoInvalidoException("Frequência deve estar entre 0% e 100%.");
            m.concluir(nota, frequencia);
            matriculaDAO.update(m);
        } catch (SQLException e) {
            throw new SgmException("Erro ao concluir matrícula.", e);
        }
    }

    public List<Matricula> listarMatriculasPorAluno(long alunoId) {
        try {
            return matriculaDAO.findByAluno(alunoId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar matrículas.", e);
        }
    }

    public Matricula buscarPorId(long id) {
        try {
            return matriculaDAO.findById(id)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Matrícula", id));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar matrícula.", e);
        }
    }
}
