package br.ufg.sgm.service;

import br.ufg.sgm.dto.RelatorioCargaHorariaDTO;
import br.ufg.sgm.dto.RelatorioGradeCurricularDTO;
import br.ufg.sgm.model.academico.*;
import br.ufg.sgm.model.enums.ModalidadeEnum;
import br.ufg.sgm.model.enums.PeriodoEnum;
import br.ufg.sgm.util.ConexaoBD;
import org.junit.*;

import java.sql.SQLException;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Casos de teste do RelatorioService — RF12, RF13 e RF15.
 */
public class RelatorioServiceTest {

    private static long cursoId;
    private static long semestreId;
    private static long disciplinaId;

    private RelatorioService     relatorioService;
    private CursoService         cursoService;
    private SemestreService      semestreService;
    private DisciplinaService    disciplinaService;
    private GradeCurricularService gradeService;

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
        relatorioService  = new RelatorioService();
        cursoService      = new CursoService();
        semestreService   = new SemestreService();
        disciplinaService = new DisciplinaService();
        gradeService      = new GradeCurricularService();

        if (cursoId == 0) {
            Curso c = new Curso("REL001", "Curso Relatório", 3200, ModalidadeEnum.PRESENCIAL);
            cursoService.cadastrarCurso(c);
            cursoId = c.getId();

            Semestre s = new Semestre(1, 2025, PeriodoEnum.PRIMEIRO, cursoId);
            semestreService.cadastrarSemestre(s, cursoId);
            semestreId = s.getId();

            Disciplina d = new Disciplina("CALC001", "Cálculo I", 60, 20, 0);
            disciplinaService.cadastrarDisciplina(d);
            disciplinaId = d.getId();

            gradeService.vincularDisciplina(semestreId, disciplinaId, true);
        }
    }

    // CT12 — Gerar grade curricular retorna DTO populado
    @Test
    public void testGerarGradeCurricular() {
        RelatorioGradeCurricularDTO rel = relatorioService.gerarGradeCurricular(cursoId);
        assertNotNull("DTO não deve ser nulo", rel);
        assertEquals("Curso Relatório", rel.getNomeCurso());
        assertFalse("Deve ter ao menos um semestre", rel.getSemestres().isEmpty());
        assertFalse("1º semestre deve ter ao menos uma disciplina",
                rel.getSemestres().get(0).getDisciplinas().isEmpty());
    }

    // CT13 — Calcular carga horária por semestre retorna totais corretos
    @Test
    public void testCalcularCargaHoraria() {
        List<RelatorioCargaHorariaDTO> lista =
                relatorioService.calcularCargaHorariaPorSemestre(cursoId);
        assertFalse("Lista não deve estar vazia", lista.isEmpty());
        RelatorioCargaHorariaDTO dto = lista.get(0);
        assertEquals(1, dto.getSemestreNumero());
        assertEquals(60, dto.getTotalTeorica());
        assertEquals(20, dto.getTotalPratica());
        assertEquals(0,  dto.getTotalDistancia());
        assertEquals(80, dto.getTotalGeral());
    }

    // CT14 — Grade de curso inexistente lança SgmException
    @Test(expected = br.ufg.sgm.exception.SgmException.class)
    public void testGradeCursoInexistente() {
        relatorioService.gerarGradeCurricular(99999L);
    }

    // CT15 — Curso sem semestres retorna lista vazia de CH
    @Test
    public void testCargaHorariaCursoSemSemestres() {
        Curso vazio = new Curso("REL002", "Curso Vazio", 100, ModalidadeEnum.EAD);
        cursoService.cadastrarCurso(vazio);
        List<RelatorioCargaHorariaDTO> lista =
                relatorioService.calcularCargaHorariaPorSemestre(vazio.getId());
        assertTrue("Deve retornar lista vazia para curso sem semestres", lista.isEmpty());
    }
}
