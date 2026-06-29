package br.ufg.sgm.ui;

import br.ufg.sgm.dto.DisciplinaGradeDTO;
import br.ufg.sgm.dto.RelatorioCargaHorariaDTO;
import br.ufg.sgm.dto.RelatorioGradeCurricularDTO;
import br.ufg.sgm.dto.SemestreGradeDTO;
import br.ufg.sgm.service.CursoService;
import br.ufg.sgm.service.RelatorioService;

import javax.swing.JOptionPane;
import java.util.List;

/** Telas de Relatórios (RF12, RF13, RF15). */
public class RelatorioUI {

    private final RelatorioService relatorioService = new RelatorioService();
    private final CursoService     cursoService     = new CursoService();
    private final CursoUI          cursoUI          = new CursoUI();

    public void menu() {
        String[] opcoes = {"Grade Curricular do Curso", "Carga Horária por Semestre", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Relatórios",
                    "SGM — Relatórios", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 2) break;
            switch (op) {
                case 0 -> relatorioGrade();
                case 1 -> relatorioCargaHoraria();
            }
        }
    }

    private void relatorioGrade() {
        var cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso."); return; }
        var curso = cursoUI.selecionarCurso(cursos, "Selecione o Curso:");
        if (curso == null) return;

        RelatorioGradeCurricularDTO rel = relatorioService.gerarGradeCurricular(curso.getId());

        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:6px'>");
        sb.append("<b>Grade Curricular — ").append(rel.getNomeCurso()).append("</b><br><br>");

        for (SemestreGradeDTO sem : rel.getSemestres()) {
            sb.append("<b>").append(sem.getNumeroSemestre()).append("º Semestre</b><br>");
            if (sem.getDisciplinas().isEmpty()) {
                sb.append("&nbsp;&nbsp;<i>Sem disciplinas vinculadas</i><br><br>");
            } else {
                sb.append("<table cellspacing='8'><tr>")
                  .append("<th align='left'>Código</th><th align='left'>Nome</th>")
                  .append("<th align='right'>CH</th><th align='left'>Tipo</th>")
                  .append("<th align='left'>Pré-requisitos</th></tr>");
                for (DisciplinaGradeDTO d : sem.getDisciplinas()) {
                    String preReqs = d.getPreRequisitos().isEmpty() ? "—"
                            : String.join(", ", d.getPreRequisitos());
                    sb.append(String.format(
                            "<tr><td><b>%s</b></td><td>%s</td><td align='right'>%dh</td><td>%s</td><td>%s</td></tr>",
                            d.getCodigo(), d.getNome(), d.getChTotal(),
                            d.isObrigatoria() ? "Obrigatória" : "Optativa", preReqs));
                }
                sb.append("</table><br>");
            }
        }
        sb.append("</body></html>");

        JOptionPane.showMessageDialog(null, sb.toString(),
                "Grade Curricular — " + rel.getNomeCurso(), JOptionPane.PLAIN_MESSAGE);
    }

    private void relatorioCargaHoraria() {
        var cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso."); return; }
        var curso = cursoUI.selecionarCurso(cursos, "Selecione o Curso:");
        if (curso == null) return;

        List<RelatorioCargaHorariaDTO> lista =
                relatorioService.calcularCargaHorariaPorSemestre(curso.getId());

        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum semestre com grade."); return; }

        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:6px'>");
        sb.append("<b>Carga Horária por Semestre — ").append(curso.getNome()).append("</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Semestre</th><th align='right'>Teórica</th>")
          .append("<th align='right'>Prática</th><th align='right'>EaD</th>")
          .append("<th align='right'>Total</th></tr>");

        int totTeo = 0, totPrat = 0, totDist = 0;
        for (RelatorioCargaHorariaDTO r : lista) {
            sb.append(String.format(
                    "<tr><td><b>%dº sem.</b></td><td align='right'>%dh</td>" +
                    "<td align='right'>%dh</td><td align='right'>%dh</td><td align='right'><b>%dh</b></td></tr>",
                    r.getSemestreNumero(),
                    r.getTotalTeorica(), r.getTotalPratica(),
                    r.getTotalDistancia(), r.getTotalGeral()));
            totTeo  += r.getTotalTeorica();
            totPrat += r.getTotalPratica();
            totDist += r.getTotalDistancia();
        }
        sb.append(String.format(
                "<tr><td><b>Total</b></td><td align='right'><b>%dh</b></td>" +
                "<td align='right'><b>%dh</b></td><td align='right'><b>%dh</b></td>" +
                "<td align='right'><b>%dh</b></td></tr>",
                totTeo, totPrat, totDist, totTeo + totPrat + totDist));
        sb.append("</table></body></html>");

        JOptionPane.showMessageDialog(null, sb.toString(),
                "Carga Horária", JOptionPane.PLAIN_MESSAGE);
    }
}
