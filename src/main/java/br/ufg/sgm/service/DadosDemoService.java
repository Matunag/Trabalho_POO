package br.ufg.sgm.service;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.academico.*;
import br.ufg.sgm.model.enums.*;
import br.ufg.sgm.model.pessoa.*;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.SQLException;
import java.sql.Statement;

/**
 * Serviço que popula o banco com um conjunto completo de dados de demonstração.
 * Útil para apresentação — apaga tudo e recria do zero.
 */
public class DadosDemoService {

    private final CursoService           cursoService    = new CursoService();
    private final SemestreService        semestreService = new SemestreService();
    private final DisciplinaService      discService     = new DisciplinaService();
    private final GradeCurricularService gradeService    = new GradeCurricularService();
    private final ProfessorService       profService     = new ProfessorService();
    private final AlunoService           alunoService    = new AlunoService();
    private final TurmaService           turmaService    = new TurmaService();
    private final MatriculaService       matService      = new MatriculaService();

    /**
     * Limpa todas as tabelas e insere um conjunto realista de dados demo.
     * Cobre: 1 curso, 4 semestres, 8 disciplinas, 5 pré-requisitos, 8 vínculos
     * de grade, 3 professores, 3 alunos, 5 turmas e 8 matrículas (ativa,
     * concluída aprovado, concluída reprovado e cancelada).
     */
    public void popularDadosDemo() {
        try {
            limparTabelas();

            // ── Curso ──────────────────────────────────────────────────
            Curso cc = new Curso("CC", "Ciência da Computação", 3000, ModalidadeEnum.PRESENCIAL);
            cursoService.cadastrarCurso(cc);

            // ── Semestres ──────────────────────────────────────────────
            Semestre s1 = new Semestre(1, 2025, PeriodoEnum.PRIMEIRO, cc.getId());
            Semestre s2 = new Semestre(2, 2025, PeriodoEnum.SEGUNDO,  cc.getId());
            Semestre s3 = new Semestre(3, 2026, PeriodoEnum.PRIMEIRO, cc.getId());
            Semestre s4 = new Semestre(4, 2026, PeriodoEnum.SEGUNDO,  cc.getId());
            semestreService.cadastrarSemestre(s1, cc.getId());
            semestreService.cadastrarSemestre(s2, cc.getId());
            semestreService.cadastrarSemestre(s3, cc.getId());
            semestreService.cadastrarSemestre(s4, cc.getId());

            // ── Disciplinas ────────────────────────────────────────────
            Disciplina intro = new Disciplina("CC001",  "Introdução à Computação",        60,  0,  0);
            Disciplina alg1  = new Disciplina("CC002",  "Algoritmos I",                   45, 30,  0);
            Disciplina mat1  = new Disciplina("MAT001", "Cálculo Diferencial e Integral",  60,  0,  0);
            Disciplina alg2  = new Disciplina("CC003",  "Algoritmos II",                  30, 45,  0);
            Disciplina poo   = new Disciplina("CC004",  "Programação Orientada a Objetos", 30, 60,  0);
            Disciplina bd    = new Disciplina("CC005",  "Banco de Dados I",               45, 30, 15);
            Disciplina es    = new Disciplina("CC006",  "Engenharia de Software",          60,  0,  0);
            Disciplina sd    = new Disciplina("CC007",  "Sistemas Distribuídos",           45, 30,  0);
            discService.cadastrarDisciplina(intro);
            discService.cadastrarDisciplina(alg1);
            discService.cadastrarDisciplina(mat1);
            discService.cadastrarDisciplina(alg2);
            discService.cadastrarDisciplina(poo);
            discService.cadastrarDisciplina(bd);
            discService.cadastrarDisciplina(es);
            discService.cadastrarDisciplina(sd);

            // ── Pré-requisitos (com verificação de ciclo ativa) ────────
            discService.adicionarPreRequisito(alg2.getId(), alg1.getId()); // CC003 exige CC002
            discService.adicionarPreRequisito(poo.getId(),  alg1.getId()); // CC004 exige CC002
            discService.adicionarPreRequisito(bd.getId(),   poo.getId());  // CC005 exige CC004
            discService.adicionarPreRequisito(es.getId(),   poo.getId());  // CC006 exige CC004
            discService.adicionarPreRequisito(sd.getId(),   bd.getId());   // CC007 exige CC005

            // ── Grade Curricular ───────────────────────────────────────
            gradeService.vincularDisciplina(s1.getId(), intro.getId(), true);
            gradeService.vincularDisciplina(s1.getId(), mat1.getId(),  true);
            gradeService.vincularDisciplina(s2.getId(), alg1.getId(),  true);
            gradeService.vincularDisciplina(s3.getId(), alg2.getId(),  true);
            gradeService.vincularDisciplina(s3.getId(), poo.getId(),   true);
            gradeService.vincularDisciplina(s4.getId(), bd.getId(),    true);
            gradeService.vincularDisciplina(s4.getId(), es.getId(),    true);
            gradeService.vincularDisciplina(s4.getId(), sd.getId(),    false); // optativa

            // ── Professores ────────────────────────────────────────────
            Professor pCarlos = new Professor("Carlos Mendes",  "74302598042", "carlos@ufg.br", "F001", TitulacaoEnum.DOUTORADO, "Computação");
            Professor pAna    = new Professor("Ana Lúcia Lima", "93178642528", "ana@ufg.br",    "F002", TitulacaoEnum.MESTRADO,   "Computação");
            Professor pPaulo  = new Professor("Paulo Ribeiro",  "12345678909", "paulo@ufg.br",  "F003", TitulacaoEnum.DOUTORADO,  "Matemática");
            profService.cadastrarProfessor(pCarlos);
            profService.cadastrarProfessor(pAna);
            profService.cadastrarProfessor(pPaulo);

            // ── Alunos ─────────────────────────────────────────────────
            Aluno aMaría = new Aluno("Maria Fernanda Oliveira", "35646720010", "maria@discente.ufg.br", "202400001", 3, cc.getId());
            Aluno aJoao  = new Aluno("João Paulo Silva",        "98765432100", "joao@discente.ufg.br",  "202400002", 1, cc.getId());
            Aluno aLucas = new Aluno("Lucas Henrique Ferreira", "11122233396", "lucas@discente.ufg.br", "202400003", 2, cc.getId());
            alunoService.cadastrarAluno(aMaría);
            alunoService.cadastrarAluno(aJoao);
            alunoService.cadastrarAluno(aLucas);

            // ── Turmas ─────────────────────────────────────────────────
            Turma tIntro = new Turma("CC001-2025.1",  intro.getId(), pCarlos.getId(), s1.getId(), 40);
            Turma tMat   = new Turma("MAT001-2025.1", mat1.getId(),  pPaulo.getId(),  s1.getId(), 35);
            Turma tAlg1  = new Turma("CC002-2025.2",  alg1.getId(),  pCarlos.getId(), s2.getId(), 30);
            Turma tAlg2  = new Turma("CC003-2026.1",  alg2.getId(),  pAna.getId(),    s3.getId(), 25);
            Turma tPOO   = new Turma("CC004-2026.1",  poo.getId(),   pCarlos.getId(), s3.getId(), 30);
            turmaService.abrirTurma(tIntro);
            turmaService.abrirTurma(tMat);
            turmaService.abrirTurma(tAlg1);
            turmaService.abrirTurma(tAlg2);
            turmaService.abrirTurma(tPOO);

            // ── Matrículas ─────────────────────────────────────────────
            // Maria: concluiu CC001 (7,5 — aprovada), MAT001 (6,0), CC002 (8,0);
            //        ativa em CC003 e CC004 (pré-requisito CC002 cumprido)
            Matricula mM1 = matService.realizarMatricula(aMaría.getId(), tIntro.getId());
            matService.concluirMatricula(mM1.getId(), 7.5, 85.0);

            Matricula mM2 = matService.realizarMatricula(aMaría.getId(), tMat.getId());
            matService.concluirMatricula(mM2.getId(), 6.0, 78.0);

            Matricula mM3 = matService.realizarMatricula(aMaría.getId(), tAlg1.getId());
            matService.concluirMatricula(mM3.getId(), 8.0, 90.0);

            matService.realizarMatricula(aMaría.getId(), tAlg2.getId()); // ativa — pré-req CC002 ✓
            matService.realizarMatricula(aMaría.getId(), tPOO.getId());  // ativa — pré-req CC002 ✓

            // João: reprovado em CC001 (4,5 / 60%); ativa em CC002 (sem pré-req)
            Matricula mJ1 = matService.realizarMatricula(aJoao.getId(), tIntro.getId());
            matService.concluirMatricula(mJ1.getId(), 4.5, 60.0); // reprovado: nota < 5,0

            matService.realizarMatricula(aJoao.getId(), tAlg1.getId()); // ativa

            // Lucas: cancelou CC002
            Matricula mL1 = matService.realizarMatricula(aLucas.getId(), tAlg1.getId());
            matService.cancelarMatricula(mL1.getId());

        } catch (SgmException e) {
            throw e;
        } catch (Exception e) {
            throw new SgmException("Erro ao popular dados demo: " + e.getMessage(), e);
        }
    }

    private void limparTabelas() throws SQLException {
        try (Statement st = ConexaoBD.getConexao().createStatement()) {
            st.executeUpdate("DELETE FROM matricula");
            st.executeUpdate("DELETE FROM grade_curricular");
            st.executeUpdate("DELETE FROM disciplina_prereq");
            st.executeUpdate("DELETE FROM turma");
            st.executeUpdate("DELETE FROM aluno");
            st.executeUpdate("DELETE FROM professor");
            st.executeUpdate("DELETE FROM semestre");
            st.executeUpdate("DELETE FROM disciplina");
            st.executeUpdate("DELETE FROM coordenador");
            st.executeUpdate("DELETE FROM curso");
        }
    }
}
