package br.ufg.sgm.ui;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.academico.Turma;
import br.ufg.sgm.model.enums.StatusTurmaEnum;
import br.ufg.sgm.service.CursoService;
import br.ufg.sgm.service.DisciplinaService;
import br.ufg.sgm.service.ProfessorService;
import br.ufg.sgm.service.SemestreService;
import br.ufg.sgm.service.TurmaService;

import javax.swing.JOptionPane;
import java.util.List;

/** Telas de Turma (RF08). */
public class TurmaUI {

    private final TurmaService      turmaService      = new TurmaService();
    private final ProfessorService  professorService  = new ProfessorService();
    private final SemestreService   semestreService   = new SemestreService();
    private final DisciplinaService disciplinaService = new DisciplinaService();
    private final CursoService      cursoService      = new CursoService();
    private final PessoaUI          pessoaUI          = new PessoaUI();
    private final CursoUI           cursoUI           = new CursoUI();
    private final DisciplinaUI      disciplinaUI      = new DisciplinaUI();

    public void menu() {
        String[] opcoes = {"Abrir Turma", "Fechar Turma", "Listar por Status",
                "Listar por Professor", "Listar por Semestre", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Turmas",
                    "SGM — Turmas", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 5) break;
            switch (op) {
                case 0 -> abrirTurma();
                case 1 -> fecharTurma();
                case 2 -> listarPorStatus();
                case 3 -> listarPorProfessor();
                case 4 -> listarPorSemestre();
            }
        }
    }

    private void abrirTurma() {
        String codigo = JOptionPane.showInputDialog("Código da turma:");
        if (codigo == null) return;
        String vagasStr = JOptionPane.showInputDialog("Número de vagas:");
        if (vagasStr == null) return;

        var profs = professorService.listarProfessores();
        if (profs.isEmpty()) { JOptionPane.showMessageDialog(null, "Cadastre um professor primeiro."); return; }
        var prof = pessoaUI.selecionarProf(profs, "Selecione o Professor:");
        if (prof == null) return;

        var cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso."); return; }
        var curso = cursoUI.selecionarCurso(cursos, "Selecione o Curso:");
        if (curso == null) return;

        var semestres = semestreService.listarPorCurso(curso.getId());
        if (semestres.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum semestre neste curso."); return; }
        var sem = cursoUI.selecionarSemestre(semestres);
        if (sem == null) return;

        var discs = disciplinaService.listarDisciplinas();
        if (discs.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma disciplina."); return; }
        var disc = disciplinaUI.selecionar(discs, "Selecione a Disciplina:");
        if (disc == null) return;

        try {
            int vagas = Integer.parseInt(vagasStr.trim());
            Turma t = new Turma(codigo.trim(), disc.getId(), prof.getId(), sem.getId(), vagas);
            turmaService.abrirTurma(t);
            JOptionPane.showMessageDialog(null, "Turma aberta!\nID: " + t.getId());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Número de vagas inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void fecharTurma() {
        List<Turma> abertas = turmaService.listarTurmasPorStatus(StatusTurmaEnum.ABERTA);
        if (abertas.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma turma aberta."); return; }
        Turma t = selecionar(abertas, "Selecione a turma para fechar:");
        if (t == null) return;
        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma fechamento da turma '" + t.getCodigo() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                turmaService.fecharTurma(t.getId());
                JOptionPane.showMessageDialog(null, "Turma fechada!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listarPorStatus() {
        StatusTurmaEnum status = (StatusTurmaEnum) JOptionPane.showInputDialog(
                null, "Status:", "Filtrar", JOptionPane.PLAIN_MESSAGE,
                null, StatusTurmaEnum.values(), StatusTurmaEnum.ABERTA);
        if (status == null) return;
        exibirLista(turmaService.listarTurmasPorStatus(status), "Turmas — " + status.name());
    }

    private void listarPorProfessor() {
        var profs = professorService.listarProfessores();
        if (profs.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum professor."); return; }
        var prof = pessoaUI.selecionarProf(profs, "Selecione o Professor:");
        if (prof == null) return;
        exibirLista(turmaService.listarTurmasPorProfessor(prof.getId()),
                "Turmas de " + prof.getNome());
    }

    private void listarPorSemestre() {
        var cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso."); return; }
        var curso = cursoUI.selecionarCurso(cursos, "Selecione o Curso:");
        if (curso == null) return;
        var semestres = semestreService.listarPorCurso(curso.getId());
        if (semestres.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum semestre."); return; }
        var sem = cursoUI.selecionarSemestre(semestres);
        if (sem == null) return;
        exibirLista(turmaService.listarTurmasPorSemestre(sem.getId()),
                "Turmas do " + sem.getNumero() + "º Semestre/" + sem.getAno());
    }

    private void exibirLista(List<Turma> turmas, String titulo) {
        if (turmas.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma turma encontrada."); return; }
        var profs = professorService.listarProfessores();
        var discs = disciplinaService.listarDisciplinas();
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>").append(titulo).append("</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Código</th><th align='left'>Disciplina</th>")
          .append("<th align='left'>Professor</th><th align='right'>Vagas</th>")
          .append("<th align='left'>Status</th></tr>");
        for (Turma t : turmas) {
            String nomeDisc = discs.stream().filter(d -> d.getId() == t.getDisciplinaId())
                    .map(d -> d.getNome()).findFirst().orElse("—");
            String nomeProf = profs.stream().filter(p -> p.getId() == t.getProfessorId())
                    .map(p -> p.getNome()).findFirst().orElse("—");
            sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td>%s</td><td align='right'>%d</td><td>%s</td></tr>",
                    t.getCodigo(), nomeDisc, nomeProf, t.getVagas(), t.getStatus().name()));
        }
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), titulo, JOptionPane.PLAIN_MESSAGE);
    }

    Turma selecionar(List<Turma> turmas, String titulo) {
        var discs = disciplinaService.listarDisciplinas();
        Object[] opts = turmas.stream()
                .map(t -> {
                    String nomeDisc = discs.stream().filter(d -> d.getId() == t.getDisciplinaId())
                            .map(d -> d.getCodigo()).findFirst().orElse("?");
                    return t.getCodigo() + " [" + nomeDisc + "] (" + t.getStatus().name() + ")";
                })
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, titulo, "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return null;
        return turmas.get(List.of(opts).indexOf(sel));
    }
}
