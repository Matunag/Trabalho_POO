package br.ufg.sgm.service;

import br.ufg.sgm.exception.PreRequisitoNaoCumpridoException;
import br.ufg.sgm.exception.TurmaSemVagaException;
import br.ufg.sgm.model.academico.*;
import br.ufg.sgm.model.enums.*;
import br.ufg.sgm.model.pessoa.Aluno;
import br.ufg.sgm.model.pessoa.Professor;
import br.ufg.sgm.util.ConexaoBD;
import org.junit.*;

import java.sql.SQLException;

import static org.junit.Assert.*;

/**
 * Casos de teste do MatriculaService.
 * Exercita RF09 (matrícula com verificação de pré-requisitos e vagas) e RF10 (cancelamento).
 */
public class MatriculaServiceTest {

    private MatriculaService matriculaService;
    private CursoService     cursoService;
    private ProfessorService professorService;
    private AlunoService     alunoService;
    private TurmaService     turmaService;
    private DisciplinaService disciplinaService;
    private SemestreService  semestreService;

    // Entidades reutilizadas entre testes
    private static long cursoId;
    private static long semestreId;
    private static long disciplinaId;
    private static long professorId;
    private static long alunoId;
    private static long turmaId;

    @BeforeClass
    public static void setupBanco() throws SQLException {
        ConexaoBD.usarBancoMemoria();
        ConexaoBD.inicializarBanco();
    }

    @AfterClass
    public static void tearDown() {
        ConexaoBD.fechar();
    }

    @Before
    public void setup() {
        matriculaService  = new MatriculaService();
        cursoService      = new CursoService();
        professorService  = new ProfessorService();
        alunoService      = new AlunoService();
        turmaService      = new TurmaService();
        disciplinaService = new DisciplinaService();
        semestreService   = new SemestreService();

        // Dados base criados uma única vez por classe
        if (cursoId == 0) {
            Curso curso = new Curso("TST001", "Curso Teste", 2000, ModalidadeEnum.PRESENCIAL);
            cursoService.cadastrarCurso(curso);
            cursoId = curso.getId();

            Semestre sem = new Semestre(1, 2025, PeriodoEnum.PRIMEIRO, cursoId);
            semestreService.cadastrarSemestre(sem, cursoId);
            semestreId = sem.getId();

            Disciplina disc = new Disciplina("ALG001", "Algoritmos", 60, 0, 0);
            disciplinaService.cadastrarDisciplina(disc);
            disciplinaId = disc.getId();

            Professor prof = new Professor("Prof. Teste", "52998224725",
                    "prof@ufg.br", "MAT999", TitulacaoEnum.MESTRADO, "INF");
            professorService.cadastrarProfessor(prof);
            professorId = prof.getId();

            Aluno aluno = new Aluno("Aluno Teste", "11144477735",
                    "aluno@ufg.br", "202500001", 1, cursoId);
            alunoService.cadastrarAluno(aluno);
            alunoId = aluno.getId();

            Turma turma = new Turma("T001-2025-1", disciplinaId, professorId, semestreId, 30);
            turmaService.abrirTurma(turma);
            turmaId = turma.getId();
        }
    }

    // CT07 — Realizar matrícula com sucesso (sem pré-requisitos)
    @Test
    public void testRealizarMatriculaSucesso() {
        // Cancela matrícula ativa prévia, se houver (garante estado limpo independente da ordem)
        matriculaService.listarMatriculasPorAluno(alunoId).stream()
                .filter(x -> x.getTurmaId() == turmaId && x.getStatus() == StatusMatriculaEnum.ATIVA)
                .findFirst()
                .ifPresent(x -> matriculaService.cancelarMatricula(x.getId()));

        Matricula m = matriculaService.realizarMatricula(alunoId, turmaId);
        assertNotNull("Matrícula deve ser retornada", m);
        assertTrue("ID deve ser positivo", m.getId() > 0);
        assertEquals(StatusMatriculaEnum.ATIVA, m.getStatus());
    }

    // CT08 — Cancelar matrícula ativa
    @Test
    public void testCancelarMatricula() {
        // Garante matrícula ativa (pode já existir do CT07)
        Matricula m;
        try {
            m = matriculaService.realizarMatricula(alunoId, turmaId);
        } catch (Exception e) {
            m = matriculaService.listarMatriculasPorAluno(alunoId).stream()
                    .filter(x -> x.getStatus() == StatusMatriculaEnum.ATIVA)
                    .findFirst().orElseThrow();
        }
        matriculaService.cancelarMatricula(m.getId());
        Matricula atualizada = matriculaService.buscarPorId(m.getId());
        assertEquals(StatusMatriculaEnum.CANCELADA, atualizada.getStatus());
    }

    // CT09 — Turma sem vagas lança TurmaSemVagaException
    @Test(expected = TurmaSemVagaException.class)
    public void testTurmaSemVaga() {
        // Cria turma com apenas 1 vaga
        Turma turmaUmaVaga = new Turma("TV1-001", disciplinaId, professorId, semestreId, 1);
        turmaService.abrirTurma(turmaUmaVaga);

        // Primeiro aluno ocupa a única vaga
        Aluno aluno1 = new Aluno("Aluno Vaga1", "74302598042",
                "vaga1@ufg.br", "202500002", 1, cursoId);
        alunoService.cadastrarAluno(aluno1);
        matriculaService.realizarMatricula(aluno1.getId(), turmaUmaVaga.getId());

        // Segundo aluno tenta entrar — turma lotada → TurmaSemVagaException
        Aluno aluno2 = new Aluno("Aluno Vaga2", "93178642528",
                "vaga2@ufg.br", "202500009", 1, cursoId);
        alunoService.cadastrarAluno(aluno2);
        matriculaService.realizarMatricula(aluno2.getId(), turmaUmaVaga.getId());
    }

    // CT10 — Pré-requisito não cumprido lança PreRequisitoNaoCumpridoException
    @Test(expected = PreRequisitoNaoCumpridoException.class)
    public void testPreRequisitoNaoCumprido() {
        Disciplina avancada = new Disciplina("ALG002", "Algoritmos Avançados", 60, 0, 0);
        disciplinaService.cadastrarDisciplina(avancada);
        disciplinaService.adicionarPreRequisito(avancada.getId(), disciplinaId);

        Turma turmaAvancada = new Turma("T002-2025-1", avancada.getId(), professorId, semestreId, 30);
        turmaService.abrirTurma(turmaAvancada);

        Aluno novo = new Aluno("Novo Aluno", "35646720010",
                "novo@ufg.br", "202500003", 1, cursoId);
        alunoService.cadastrarAluno(novo);

        // Aluno não tem ALG001 aprovado → deve lançar
        matriculaService.realizarMatricula(novo.getId(), turmaAvancada.getId());
    }

    // CT11 — Listar matrículas por aluno retorna lista não vazia
    @Test
    public void testListarMatriculasPorAluno() {
        // Garante uma matrícula existente independente da ordem de execução dos testes
        try { matriculaService.realizarMatricula(alunoId, turmaId); } catch (Exception ignored) {}
        var lista = matriculaService.listarMatriculasPorAluno(alunoId);
        assertFalse("Aluno deve ter ao menos uma matrícula", lista.isEmpty());
    }
}
