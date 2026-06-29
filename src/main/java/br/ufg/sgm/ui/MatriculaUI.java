package br.ufg.sgm.ui;

import br.ufg.sgm.exception.PreRequisitoNaoCumpridoException;
import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.exception.TurmaSemVagaException;
import br.ufg.sgm.model.academico.Matricula;
import br.ufg.sgm.model.academico.Turma;
import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import br.ufg.sgm.model.enums.StatusTurmaEnum;
import br.ufg.sgm.service.AlunoService;
import br.ufg.sgm.service.MatriculaService;
import br.ufg.sgm.service.TurmaService;

import javax.swing.JOptionPane;
import java.util.List;
import java.util.stream.Collectors;

/** Telas de Matrícula (RF09, RF10). */
public class MatriculaUI {

    private final MatriculaService matriculaService = new MatriculaService();
    private final AlunoService     alunoService     = new AlunoService();
    private final TurmaService     turmaService     = new TurmaService();
    private final PessoaUI         pessoaUI         = new PessoaUI();
    private final TurmaUI          turmaUI          = new TurmaUI();

    public void menu() {
        String[] opcoes = {"Realizar Matrícula", "Cancelar Matrícula",
                "Matrículas por Aluno", "Consultar Matrícula", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Matrículas",
                    "SGM — Matrículas", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 4) break;
            switch (op) {
                case 0 -> realizarMatricula();
                case 1 -> cancelarMatricula();
                case 2 -> listarPorAluno();
                case 3 -> consultarMatricula();
            }
        }
    }

    private void realizarMatricula() {
        var alunos = alunoService.listarAlunos();
        if (alunos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum aluno cadastrado."); return; }
        var aluno = pessoaUI.selecionarAluno(alunos, "Selecione o Aluno:");
        if (aluno == null) return;

        var turmasAbertas = turmaService.listarTurmasPorStatus(StatusTurmaEnum.ABERTA);
        if (turmasAbertas.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma turma aberta."); return; }
        Turma turma = turmaUI.selecionar(turmasAbertas, "Selecione a Turma:");
        if (turma == null) return;

        try {
            Matricula m = matriculaService.realizarMatricula(aluno.getId(), turma.getId());
            JOptionPane.showMessageDialog(null,
                    "Matrícula realizada com sucesso!\nID: " + m.getId(),
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (PreRequisitoNaoCumpridoException e) {
            String pendentes = e.getDisciplinasPendentes().stream()
                    .collect(Collectors.joining("\n• ", "• ", ""));
            JOptionPane.showMessageDialog(null,
                    "Pré-requisitos não cumpridos:\n\n" + pendentes,
                    "Pré-requisitos Pendentes", JOptionPane.WARNING_MESSAGE);
        } catch (TurmaSemVagaException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(),
                    "Turma Sem Vagas", JOptionPane.WARNING_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void cancelarMatricula() {
        var alunos = alunoService.listarAlunos();
        if (alunos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum aluno."); return; }
        var aluno = pessoaUI.selecionarAluno(alunos, "Selecione o Aluno:");
        if (aluno == null) return;

        List<Matricula> ativas = matriculaService.listarMatriculasPorAluno(aluno.getId()).stream()
                .filter(m -> m.getStatus() == StatusMatriculaEnum.ATIVA)
                .toList();

        if (ativas.isEmpty()) { JOptionPane.showMessageDialog(null, "Aluno não possui matrículas ativas."); return; }

        var todasTurmas = turmaService.listarTodas();
        Matricula m = selecionarMatricula(ativas, "Selecione a matrícula para cancelar:", todasTurmas);
        if (m == null) return;

        String codTurma = todasTurmas.stream().filter(t -> t.getId() == m.getTurmaId())
                .map(Turma::getCodigo).findFirst().orElse("ID " + m.getTurmaId());

        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma cancelamento da matrícula #" + m.getId() + " (Turma: " + codTurma + ")?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                matriculaService.cancelarMatricula(m.getId());
                JOptionPane.showMessageDialog(null, "Matrícula cancelada!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listarPorAluno() {
        var alunos = alunoService.listarAlunos();
        if (alunos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum aluno."); return; }
        var aluno = pessoaUI.selecionarAluno(alunos, "Selecione o Aluno:");
        if (aluno == null) return;

        List<Matricula> matriculas = matriculaService.listarMatriculasPorAluno(aluno.getId());
        if (matriculas.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhuma matrícula."); return; }

        var todasTurmas = turmaService.listarTodas();
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>Matrículas de ").append(aluno.getNome()).append("</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Turma</th><th align='left'>Status</th>")
          .append("<th align='right'>Nota</th><th align='right'>Freq.</th></tr>");
        for (Matricula mat : matriculas) {
            String codTurma = todasTurmas.stream().filter(t -> t.getId() == mat.getTurmaId())
                    .map(Turma::getCodigo).findFirst().orElse("ID " + mat.getTurmaId());
            sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td align='right'>%s</td><td align='right'>%s</td></tr>",
                    codTurma, mat.getStatus().name(),
                    mat.getNotaFinal()  != null ? String.format("%.1f", mat.getNotaFinal())    : "—",
                    mat.getFrequencia() != null ? String.format("%.0f%%", mat.getFrequencia()) : "—"));
        }
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), "Matrículas", JOptionPane.PLAIN_MESSAGE);
    }

    private void consultarMatricula() {
        String idStr = JOptionPane.showInputDialog("ID da matrícula:");
        if (idStr == null) return;
        try {
            long id = Long.parseLong(idStr.trim());
            Matricula m = matriculaService.buscarPorId(id);
            var todasTurmas = turmaService.listarTodas();
            String codTurma = todasTurmas.stream().filter(t -> t.getId() == m.getTurmaId())
                    .map(Turma::getCodigo).findFirst().orElse("ID " + m.getTurmaId());
            String info = String.format(
                    "<html><body style='font-family:sans-serif;padding:4px'>" +
                    "<b>Matrícula #%d</b><br><br>" +
                    "<table cellspacing='8'>" +
                    "<tr><td>Turma</td><td><b>%s</b></td></tr>" +
                    "<tr><td>Status</td><td><b>%s</b></td></tr>" +
                    "<tr><td>Nota Final</td><td>%s</td></tr>" +
                    "<tr><td>Frequência</td><td>%s</td></tr>" +
                    "</table></body></html>",
                    m.getId(), codTurma, m.getStatus().name(),
                    m.getNotaFinal()  != null ? String.format("%.1f", m.getNotaFinal())    : "—",
                    m.getFrequencia() != null ? String.format("%.0f%%", m.getFrequencia()) : "—");
            JOptionPane.showMessageDialog(null, info, "Matrícula", JOptionPane.PLAIN_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "ID inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Matricula selecionarMatricula(List<Matricula> lista, String titulo, List<Turma> todasTurmas) {
        Object[] opts = lista.stream()
                .map(m -> {
                    String codTurma = todasTurmas.stream().filter(t -> t.getId() == m.getTurmaId())
                            .map(Turma::getCodigo).findFirst().orElse("ID " + m.getTurmaId());
                    return "#" + m.getId() + " | " + codTurma + " — " + m.getStatus().name();
                })
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, titulo, "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return null;
        return lista.get(List.of(opts).indexOf(sel));
    }
}
