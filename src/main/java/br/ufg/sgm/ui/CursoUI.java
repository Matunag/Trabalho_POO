package br.ufg.sgm.ui;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.academico.Curso;
import br.ufg.sgm.model.academico.Semestre;
import br.ufg.sgm.model.enums.ModalidadeEnum;
import br.ufg.sgm.model.enums.PeriodoEnum;
import br.ufg.sgm.service.CursoService;
import br.ufg.sgm.service.SemestreService;

import javax.swing.JOptionPane;
import java.util.List;

/** Telas de Curso e Semestre (RF01, RF02). */
public class CursoUI {

    private final CursoService    cursoService    = new CursoService();
    private final SemestreService semestreService = new SemestreService();

    public void menu() {
        String[] opcoes = {"Cadastrar", "Editar", "Excluir", "Listar", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Cursos",
                    "SGM — Cursos", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 4) break;
            switch (op) {
                case 0 -> cadastrar();
                case 1 -> editar();
                case 2 -> excluir();
                case 3 -> listar();
            }
        }
    }

    public void menuSemestres() {
        List<Curso> cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Nenhum curso cadastrado.");
            return;
        }
        Curso curso = selecionarCurso(cursos, "Selecione o Curso");
        if (curso == null) return;

        String[] opcoes = {"Cadastrar Semestre", "Excluir Semestre", "Listar Semestres", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null,
                    "Semestres de: " + curso.getNome(),
                    "SGM — Semestres", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 3) break;
            switch (op) {
                case 0 -> cadastrarSemestre(curso.getId());
                case 1 -> excluirSemestre(curso.getId());
                case 2 -> listarSemestres(curso.getId());
            }
        }
    }

    private void cadastrar() {
        String codigo = JOptionPane.showInputDialog("Código do curso:");
        if (codigo == null) return;
        String nome = JOptionPane.showInputDialog("Nome do curso:");
        if (nome == null) return;
        String chStr = JOptionPane.showInputDialog("Carga horária total (h):");
        if (chStr == null) return;

        ModalidadeEnum modalidade = (ModalidadeEnum) JOptionPane.showInputDialog(
                null, "Modalidade:", "Modalidade",
                JOptionPane.PLAIN_MESSAGE, null,
                ModalidadeEnum.values(), ModalidadeEnum.PRESENCIAL);
        if (modalidade == null) return;

        try {
            int ch = Integer.parseInt(chStr.trim());
            Curso c = new Curso(codigo.trim(), nome.trim(), ch, modalidade);
            cursoService.cadastrarCurso(c);
            JOptionPane.showMessageDialog(null, "Curso cadastrado com sucesso!\nID: " + c.getId());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Carga horária inválida.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editar() {
        List<Curso> cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso cadastrado."); return; }
        Curso c = selecionarCurso(cursos, "Selecione o curso para editar");
        if (c == null) return;

        String nome = JOptionPane.showInputDialog("Novo nome (atual: " + c.getNome() + "):");
        if (nome != null && !nome.isBlank()) c.setNome(nome.trim());

        String chStr = JOptionPane.showInputDialog("Nova CH total (atual: " + c.getCargaHorariaTotal() + "):");
        if (chStr != null && !chStr.isBlank()) {
            try { c.setCargaHorariaTotal(Integer.parseInt(chStr.trim())); }
            catch (NumberFormatException ignored) {}
        }

        try {
            cursoService.editarCurso(c);
            JOptionPane.showMessageDialog(null, "Curso atualizado com sucesso!");
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluir() {
        List<Curso> cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso cadastrado."); return; }
        Curso c = selecionarCurso(cursos, "Selecione o curso para excluir");
        if (c == null) return;

        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma exclusão do curso '" + c.getNome() + "'?", "Confirmar",
                JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                cursoService.excluirCurso(c.getId());
                JOptionPane.showMessageDialog(null, "Curso excluído com sucesso!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listar() {
        List<Curso> cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum curso cadastrado."); return; }
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>Cursos cadastrados</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Código</th><th align='left'>Nome</th>")
          .append("<th align='left'>Modalidade</th><th align='left'>CH Total</th></tr>");
        for (Curso c : cursos)
            sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td>%s</td><td>%dh</td></tr>",
                    c.getCodigo(), c.getNome(),
                    c.getModalidade().getDescricao(), c.getCargaHorariaTotal()));
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), "Cursos", JOptionPane.PLAIN_MESSAGE);
    }

    private void cadastrarSemestre(long cursoId) {
        String numStr = JOptionPane.showInputDialog("Número do semestre (ex.: 1, 2...):");
        if (numStr == null) return;
        String anoStr = JOptionPane.showInputDialog("Ano letivo (ex.: 2025):");
        if (anoStr == null) return;

        PeriodoEnum periodo = (PeriodoEnum) JOptionPane.showInputDialog(
                null, "Período:", "Período",
                JOptionPane.PLAIN_MESSAGE, null,
                PeriodoEnum.values(), PeriodoEnum.PRIMEIRO);
        if (periodo == null) return;

        try {
            Semestre s = new Semestre(
                    Integer.parseInt(numStr.trim()),
                    Integer.parseInt(anoStr.trim()),
                    periodo, cursoId);
            semestreService.cadastrarSemestre(s, cursoId);
            JOptionPane.showMessageDialog(null, "Semestre cadastrado!\nID: " + s.getId());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Número ou ano inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluirSemestre(long cursoId) {
        List<Semestre> semestres = semestreService.listarPorCurso(cursoId);
        if (semestres.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum semestre cadastrado."); return; }
        Semestre s = selecionarSemestre(semestres);
        if (s == null) return;
        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma exclusão do Semestre " + s.getNumero() + "/" + s.getAno() + "?\n" +
                "(As disciplinas da grade deste semestre também serão desvinculadas)",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                semestreService.excluirSemestre(s.getId());
                JOptionPane.showMessageDialog(null, "Semestre excluído!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listarSemestres(long cursoId) {
        List<Semestre> semestres = semestreService.listarPorCurso(cursoId);
        if (semestres.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum semestre cadastrado."); return; }
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>Semestres cadastrados</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Semestre</th><th align='left'>Período</th><th align='left'>Ano</th></tr>");
        for (Semestre s : semestres)
            sb.append(String.format("<tr><td><b>%dº</b></td><td>%s</td><td>%d</td></tr>",
                    s.getNumero(), s.getPeriodo().getDescricao(), s.getAno()));
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), "Semestres", JOptionPane.PLAIN_MESSAGE);
    }

    // helpers de seleção
    Curso selecionarCurso(List<Curso> cursos, String titulo) {
        Object[] opcoes = cursos.stream()
                .map(c -> "[" + c.getId() + "] " + c.getCodigo() + " — " + c.getNome())
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, titulo, "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
        if (sel == null) return null;
        int idx = List.of(opcoes).indexOf(sel);
        return cursos.get(idx);
    }

    Semestre selecionarSemestre(List<Semestre> semestres) {
        Object[] opcoes = semestres.stream()
                .map(s -> "[" + s.getId() + "] " + s.getNumero() + "º/" + s.getAno())
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, "Selecione o semestre:", "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
        if (sel == null) return null;
        return semestres.get(List.of(opcoes).indexOf(sel));
    }
}
