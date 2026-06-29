package br.ufg.sgm.model;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.academico.Matricula;
import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Testes unitários da entidade Matrícula — transições de estado e regras de negócio.
 */
public class MatriculaTest {

    // CT16 — Nova matrícula começa com status ATIVA
    @Test
    public void testStatusInicial() {
        Matricula m = new Matricula(1L, 1L);
        assertEquals(StatusMatriculaEnum.ATIVA, m.getStatus());
    }

    // CT17 — Cancelar matrícula ativa muda status para CANCELADA
    @Test
    public void testCancelar() {
        Matricula m = new Matricula(1L, 1L);
        m.cancelar();
        assertEquals(StatusMatriculaEnum.CANCELADA, m.getStatus());
    }

    // CT18 — Cancelar matrícula já cancelada lança SgmException
    @Test(expected = SgmException.class)
    public void testCancelarJaCancelada() {
        Matricula m = new Matricula(1L, 1L);
        m.cancelar();
        m.cancelar(); // segunda vez deve lançar
    }

    // CT19 — Concluir matrícula com aprovação
    @Test
    public void testConcluirAprovado() {
        Matricula m = new Matricula(1L, 1L);
        m.concluir(8.5, 90.0);
        assertEquals(StatusMatriculaEnum.CONCLUIDA, m.getStatus());
        assertTrue("Deve estar aprovado", m.isAprovado());
    }

    // CT20 — Concluir matrícula com reprovação por nota
    @Test
    public void testConcluirReprovadoPorNota() {
        Matricula m = new Matricula(1L, 1L);
        m.concluir(4.0, 90.0);
        assertFalse("Deve estar reprovado (nota < 5)", m.isAprovado());
    }

    // CT21 — Concluir matrícula com reprovação por frequência
    @Test
    public void testConcluirReprovadoPorFrequencia() {
        Matricula m = new Matricula(1L, 1L);
        m.concluir(8.0, 70.0);
        assertFalse("Deve estar reprovado (freq < 75%)", m.isAprovado());
    }

    // CT22 — isAprovado em matrícula ativa lança SgmException
    @Test(expected = SgmException.class)
    public void testIsAprovadoEmAtiva() {
        Matricula m = new Matricula(1L, 1L);
        m.isAprovado(); // não foi concluída
    }
}
