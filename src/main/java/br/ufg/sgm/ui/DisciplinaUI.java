package br.ufg.sgm.ui;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.academico.Disciplina;
import br.ufg.sgm.model.academico.GradeCurricular;
import br.ufg.sgm.model.academico.Semestre;
import br.ufg.sgm.service.CursoService;
import br.ufg.sgm.service.DisciplinaService;
import br.ufg.sgm.service.GradeCurricularService;
import br.ufg.sgm.service.SemestreService;

import javax.swing.JOptionPane;
import java.util.List;

/** Telas de Disciplina e Grade Curricular (RF03, RF04, RF05, RF11). */
public class DisciplinaUI {

    private final DisciplinaService      disciplinaService = new DisciplinaService();
    private final GradeCurricularService gradeService      = new GradeCurricularService();
    private final CursoService           cursoService      = new CursoService();
    private final SemestreService        semestreService   = new SemestreService();
    private final CursoUI                cursoUI           = new CursoUI();

    public void menu() {
        String[] opcoes = {"Cadastrar", "Editar", "Excluir", "Listar",
                "Definir Pré-requisitos", "Compor Grade Curricular", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Disciplinas",
                    "SGM — Disciplinas", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 6) break;
            switch (op) {
                case 0 -> cadastrar();
                case 1 -> editar();
                case 2 -> excluir();
                case 3 -> listar();
                case 4 -> definirPreRequisitos();
                case 5 -> composGrade();
            }
        }
    }

    private void cadastrar() {
        String codigo = JOptionPane.showInputDialog("Código da disciplina:");
        if (codigo == null) return;
        String nome = JOptionPane.showInputDialog("Nome:");
        if (nome == null) return;
        String teoStr  = JOptionPane.showInputDialog("CH Teórica (h):");
        String pratStr = JOptionPane.showInputDialog("CH Prática (h):");
        String distStr = JOptionPane.showInputDialog("CH a Distância (h):");
        try {
            Disciplina d = new Disciplina(codigo.trim(), nome.trim(),
                    parseInt(teoStr), parseInt(pratStr), parseInt(distStr));
            disciplinaService.cadastrarDisciplina(d);
            JOptionPane.showMessageDialog(null, "Disciplina cadastrada!\nID: " + d.getId());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Valores de CH inválidos.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editar() {
        List<Disciplina> lista = disciplinaService.listarDisciplinas();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma disciplina."); return; }
        Disciplina d = selecionar(lista, "Selecione para editar");
        if (d == null) return;

        String nome = JOptionPane.showInputDialog("Novo nome (atual: " + d.getNome() + "):");
        if (nome != null && !nome.isBlank()) d.setNome(nome.trim());

        String teoStr = JOptionPane.showInputDialog("Nova CH Teórica (atual: " + d.getChTeorica() + "):");
        if (teoStr != null && !teoStr.isBlank()) {
            try { d.setChTeorica(Integer.parseInt(teoStr.trim())); } catch (NumberFormatException ignored) {}
        }

        String pratStr = JOptionPane.showInputDialog("Nova CH Prática (atual: " + d.getChPratica() + "):");
        if (pratStr != null && !pratStr.isBlank()) {
            try { d.setChPratica(Integer.parseInt(pratStr.trim())); } catch (NumberFormatException ignored) {}
        }

        try {
            disciplinaService.editarDisciplina(d);
            JOptionPane.showMessageDialog(null, "Disciplina atualizada!");
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluir() {
        List<Disciplina> lista = disciplinaService.listarDisciplinas();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma disciplina."); return; }
        Disciplina d = selecionar(lista, "Selecione para excluir");
        if (d == null) return;
        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma exclusão de '" + d.getNome() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                disciplinaService.excluirDisciplina(d.getId());
                JOptionPane.showMessageDialog(null, "Disciplina excluída!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listar() {
        List<Disciplina> lista = disciplinaService.listarDisciplinas();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma disciplina."); return; }
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>Disciplinas cadastradas</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Código</th><th align='left'>Nome</th>")
          .append("<th align='right'>Teórica</th><th align='right'>Prática</th>")
          .append("<th align='right'>EaD</th><th align='right'>Total</th></tr>");
        for (Disciplina d : lista)
            sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td>"+
                            "<td align='right'>%dh</td><td align='right'>%dh</td>"+
                            "<td align='right'>%dh</td><td align='right'><b>%dh</b></td></tr>",
                    d.getCodigo(), d.getNome(),
                    d.getChTeorica(), d.getChPratica(), d.getChDistancia(), d.getChTotal()));
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), "Disciplinas", JOptionPane.PLAIN_MESSAGE);
    }

    private void definirPreRequisitos() {
        List<Disciplina> lista = disciplinaService.listarDisciplinas();
        if (lista.size() < 2) { JOptionPane.showMessageDialog(null, "Precisam existir pelo menos 2 disciplinas."); return; }
        Disciplina d = selecionar(lista, "Disciplina que EXIGE pré-requisito:");
        if (d == null) return;

        String[] opcoes = {"Adicionar Pré-requisito", "Remover Pré-requisito", "Ver Pré-requisitos", "Voltar"};
        int op = JOptionPane.showOptionDialog(null, "Pré-requisitos de: " + d.getNome(),
                "Pré-requisitos", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);

        if (op == 0) {
            // Filtra a disciplina selecionada para evitar self-reference na lista
            List<Disciplina> candidatos = lista.stream()
                    .filter(x -> x.getId() != d.getId()).toList();
            Disciplina pre = selecionar(candidatos, "Selecione o pré-requisito:");
            if (pre != null) {
                try {
                    disciplinaService.adicionarPreRequisito(d.getId(), pre.getId());
                    JOptionPane.showMessageDialog(null, "Pré-requisito adicionado!");
                } catch (SgmException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
                }
            }
        } else if (op == 1) {
            List<Disciplina> preReqs = disciplinaService.listarPreRequisitos(d.getId());
            if (preReqs.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum pré-requisito definido."); return; }
            Disciplina pre = selecionar(preReqs, "Selecione o pré-requisito a remover:");
            if (pre != null) {
                try {
                    disciplinaService.removerPreRequisito(d.getId(), pre.getId());
                    JOptionPane.showMessageDialog(null, "Pré-requisito removido!");
                } catch (SgmException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
                }
            }
        } else if (op == 2) {
            List<Disciplina> preReqs = disciplinaService.listarPreRequisitos(d.getId());
            if (preReqs.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum pré-requisito cadastrado."); return; }
            StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
            sb.append("<b>Pré-requisitos de ").append(d.getNome()).append("</b><br><br>");
            sb.append("<table cellspacing='8'><tr><th align='left'>Código</th><th align='left'>Nome</th><th align='right'>CH</th></tr>");
            for (Disciplina p : preReqs)
                sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td align='right'>%dh</td></tr>",
                        p.getCodigo(), p.getNome(), p.getChTotal()));
            sb.append("</table></body></html>");
            JOptionPane.showMessageDialog(null, sb.toString(), "Pré-requisitos", JOptionPane.PLAIN_MESSAGE);
        }
    }

    private void composGrade() {
        var cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso."); return; }
        var curso = cursoUI.selecionarCurso(cursos, "Selecione o Curso:");
        if (curso == null) return;

        List<Semestre> semestres = semestreService.listarPorCurso(curso.getId());
        if (semestres.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum semestre neste curso."); return; }
        Semestre sem = cursoUI.selecionarSemestre(semestres);
        if (sem == null) return;

        String[] opcs = {"Vincular Disciplina", "Desvincular Disciplina", "Listar Grade", "Voltar"};
        int op = JOptionPane.showOptionDialog(null,
                "Grade do " + sem.getNumero() + "º Semestre — " + curso.getNome(),
                "Grade Curricular", JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, opcs, opcs[0]);

        if (op == 0) {
            List<Disciplina> discs = disciplinaService.listarDisciplinas();
            if (discs.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma disciplina."); return; }
            Disciplina d = selecionar(discs, "Selecione a disciplina:");
            if (d == null) return;
            int obrigConf = JOptionPane.showConfirmDialog(null, "É obrigatória?", "Obrigatoriedade", JOptionPane.YES_NO_OPTION);
            try {
                gradeService.vincularDisciplina(sem.getId(), d.getId(), obrigConf == JOptionPane.YES_OPTION);
                JOptionPane.showMessageDialog(null, "Disciplina vinculada à grade!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        } else if (op == 1) {
            List<GradeCurricular> grade = gradeService.listarDisciplinasPorSemestre(sem.getId());
            if (grade.isEmpty()) { JOptionPane.showMessageDialog(null, "Grade vazia."); return; }
            // Monta opções com nome da disciplina em vez de ID
            List<Disciplina> todasDiscs = disciplinaService.listarDisciplinas();
            Object[] opts = grade.stream().map(g -> {
                String nomeDisc = todasDiscs.stream().filter(d -> d.getId() == g.getDisciplinaId())
                        .map(d -> d.getCodigo() + " — " + d.getNome()).findFirst().orElse("ID " + g.getDisciplinaId());
                return nomeDisc + (g.isObrigatoria() ? " (Obrig.)" : " (Opt.)");
            }).toArray();
            Object sel = JOptionPane.showInputDialog(null, "Selecione para remover:", "Desvincular",
                    JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
            if (sel != null) {
                int idx = List.of(opts).indexOf(sel);
                try {
                    gradeService.desvincularDisciplina(grade.get(idx).getId());
                    JOptionPane.showMessageDialog(null, "Disciplina desvinculada!");
                } catch (SgmException e) {
                    JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
                }
            }
        } else if (op == 2) {
            List<GradeCurricular> grade = gradeService.listarDisciplinasPorSemestre(sem.getId());
            if (grade.isEmpty()) { JOptionPane.showMessageDialog(null, "Grade vazia."); return; }
            StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
            sb.append("<b>Grade do ").append(sem.getNumero()).append("º Semestre — ").append(curso.getNome()).append("</b><br><br>");
            sb.append("<table cellspacing='10'><tr>")
              .append("<th align='left'>Código</th><th align='left'>Nome</th>")
              .append("<th align='right'>CH</th><th align='left'>Tipo</th></tr>");
            for (GradeCurricular g : grade) {
                try {
                    Disciplina d = disciplinaService.buscarPorId(g.getDisciplinaId());
                    sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td align='right'>%dh</td><td>%s</td></tr>",
                            d.getCodigo(), d.getNome(), d.getChTotal(),
                            g.isObrigatoria() ? "Obrigatória" : "Optativa"));
                } catch (Exception ignored) {}
            }
            sb.append("</table></body></html>");
            JOptionPane.showMessageDialog(null, sb.toString(), "Grade Curricular", JOptionPane.PLAIN_MESSAGE);
        }
    }

    Disciplina selecionar(List<Disciplina> lista, String titulo) {
        Object[] opts = lista.stream()
                .map(d -> "[" + d.getId() + "] " + d.getCodigo() + " — " + d.getNome())
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, titulo, "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return null;
        return lista.get(List.of(opts).indexOf(sel));
    }

    private int parseInt(String s) {
        return (s == null || s.isBlank()) ? 0 : Integer.parseInt(s.trim());
    }
}
