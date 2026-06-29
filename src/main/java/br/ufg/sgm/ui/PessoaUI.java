package br.ufg.sgm.ui;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.enums.TitulacaoEnum;
import br.ufg.sgm.model.pessoa.Aluno;
import br.ufg.sgm.model.pessoa.Professor;
import br.ufg.sgm.service.AlunoService;
import br.ufg.sgm.service.CursoService;
import br.ufg.sgm.service.ProfessorService;

import javax.swing.JOptionPane;
import java.util.List;

/** Telas de Professor e Aluno (RF06, RF07). */
public class PessoaUI {

    private final ProfessorService professorService = new ProfessorService();
    private final AlunoService     alunoService     = new AlunoService();
    private final CursoService     cursoService     = new CursoService();
    private final CursoUI          cursoUI          = new CursoUI();

    // ──────────────────────────── PROFESSORES ────────────────────────────

    public void menuProfessores() {
        String[] opcoes = {"Cadastrar", "Editar", "Excluir", "Listar", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Professores",
                    "SGM — Professores", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 4) break;
            switch (op) {
                case 0 -> cadastrarProfessor();
                case 1 -> editarProfessor();
                case 2 -> excluirProfessor();
                case 3 -> listarProfessores();
            }
        }
    }

    private void cadastrarProfessor() {
        String nome  = JOptionPane.showInputDialog("Nome:");
        if (nome == null) return;
        String cpf   = JOptionPane.showInputDialog("CPF (somente números):");
        if (cpf == null) return;
        String email = JOptionPane.showInputDialog("E-mail:");
        String mat   = JOptionPane.showInputDialog("Matrícula funcional:");
        if (mat == null) return;
        String depto = JOptionPane.showInputDialog("Departamento:");

        TitulacaoEnum tit = (TitulacaoEnum) JOptionPane.showInputDialog(
                null, "Titulação:", "Titulação",
                JOptionPane.PLAIN_MESSAGE, null,
                TitulacaoEnum.values(), TitulacaoEnum.GRADUACAO);
        if (tit == null) return;

        try {
            Professor p = new Professor(nome.trim(), cpf.trim(),
                    email != null ? email.trim() : "",
                    mat.trim(), tit, depto != null ? depto.trim() : "");
            professorService.cadastrarProfessor(p);
            JOptionPane.showMessageDialog(null, "Professor cadastrado!\nID: " + p.getId());
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarProfessor() {
        List<Professor> lista = professorService.listarProfessores();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum professor."); return; }
        Professor p = selecionarProf(lista, "Selecione para editar");
        if (p == null) return;

        String nome = JOptionPane.showInputDialog("Novo nome (atual: " + p.getNome() + "):");
        if (nome != null && !nome.isBlank()) p.setNome(nome.trim());

        String email = JOptionPane.showInputDialog("Novo e-mail (atual: " + p.getEmail() + "):");
        if (email != null && !email.isBlank()) p.setEmail(email.trim());

        try {
            professorService.editarProfessor(p);
            JOptionPane.showMessageDialog(null, "Professor atualizado!");
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluirProfessor() {
        List<Professor> lista = professorService.listarProfessores();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum professor."); return; }
        Professor p = selecionarProf(lista, "Selecione para excluir");
        if (p == null) return;
        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma exclusão de '" + p.getNome() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                professorService.excluirProfessor(p.getId());
                JOptionPane.showMessageDialog(null, "Professor excluído!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listarProfessores() {
        List<Professor> lista = professorService.listarProfessores();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum professor."); return; }
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>Professores cadastrados</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Nome</th><th align='left'>Matrícula</th>")
          .append("<th align='left'>Titulação</th><th align='left'>Depto.</th></tr>");
        for (Professor p : lista)
            sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td>%s</td><td>%s</td></tr>",
                    p.getNome(), p.getMatricula(),
                    p.getTitulacao().getDescricao(), p.getDepartamento()));
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), "Professores", JOptionPane.PLAIN_MESSAGE);
    }

    // ──────────────────────────── ALUNOS ────────────────────────────

    public void menuAlunos() {
        String[] opcoes = {"Cadastrar", "Editar", "Excluir", "Listar", "Voltar"};
        while (true) {
            int op = JOptionPane.showOptionDialog(null, "Módulo de Alunos",
                    "SGM — Alunos", JOptionPane.DEFAULT_OPTION,
                    JOptionPane.PLAIN_MESSAGE, null, opcoes, opcoes[0]);
            if (op < 0 || op == 4) break;
            switch (op) {
                case 0 -> cadastrarAluno();
                case 1 -> editarAluno();
                case 2 -> excluirAluno();
                case 3 -> listarAlunos();
            }
        }
    }

    private void cadastrarAluno() {
        var cursos = cursoService.listarCursos();
        if (cursos.isEmpty()) { JOptionPane.showMessageDialog(null, "Cadastre um curso primeiro."); return; }

        String nome  = JOptionPane.showInputDialog("Nome:");
        if (nome == null) return;
        String cpf   = JOptionPane.showInputDialog("CPF (somente números):");
        if (cpf == null) return;
        String email = JOptionPane.showInputDialog("E-mail:");
        String mat   = JOptionPane.showInputDialog("Matrícula acadêmica:");
        if (mat == null) return;
        String perStr = JOptionPane.showInputDialog("Período atual:");

        var curso = cursoUI.selecionarCurso(cursos, "Selecione o Curso do Aluno:");
        if (curso == null) return;

        try {
            Aluno a = new Aluno(nome.trim(), cpf.trim(),
                    email != null ? email.trim() : "",
                    mat.trim(),
                    perStr != null ? Integer.parseInt(perStr.trim()) : 1,
                    curso.getId());
            alunoService.cadastrarAluno(a);
            JOptionPane.showMessageDialog(null, "Aluno cadastrado!\nID: " + a.getId());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Período inválido.", "Erro", JOptionPane.ERROR_MESSAGE);
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void editarAluno() {
        List<Aluno> lista = alunoService.listarAlunos();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum aluno."); return; }
        Aluno a = selecionarAluno(lista, "Selecione para editar");
        if (a == null) return;

        String nome = JOptionPane.showInputDialog("Novo nome (atual: " + a.getNome() + "):");
        if (nome != null && !nome.isBlank()) a.setNome(nome.trim());

        String perStr = JOptionPane.showInputDialog("Novo período (atual: " + a.getPeriodoAtual() + "):");
        if (perStr != null && !perStr.isBlank()) {
            try { a.setPeriodoAtual(Integer.parseInt(perStr.trim())); } catch (NumberFormatException ignored) {}
        }

        try {
            alunoService.editarAluno(a);
            JOptionPane.showMessageDialog(null, "Aluno atualizado!");
        } catch (SgmException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void excluirAluno() {
        List<Aluno> lista = alunoService.listarAlunos();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum aluno."); return; }
        Aluno a = selecionarAluno(lista, "Selecione para excluir");
        if (a == null) return;
        int conf = JOptionPane.showConfirmDialog(null,
                "Confirma exclusão de '" + a.getNome() + "'?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (conf == JOptionPane.YES_OPTION) {
            try {
                alunoService.excluirAluno(a.getId());
                JOptionPane.showMessageDialog(null, "Aluno excluído!");
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void listarAlunos() {
        List<Aluno> lista = alunoService.listarAlunos();
        if (lista.isEmpty()) { JOptionPane.showMessageDialog(null, "Nenhum aluno."); return; }
        var cursos = cursoService.listarCursos();
        StringBuilder sb = new StringBuilder("<html><body style='font-family:sans-serif;padding:4px'>");
        sb.append("<b>Alunos cadastrados</b><br><br>");
        sb.append("<table cellspacing='10'><tr>")
          .append("<th align='left'>Nome</th><th align='left'>Matrícula</th>")
          .append("<th align='left'>Período</th><th align='left'>Curso</th></tr>");
        for (Aluno a : lista) {
            String nomeCurso = cursos.stream().filter(c -> c.getId() == a.getCursoId())
                    .map(c -> c.getNome()).findFirst().orElse("—");
            sb.append(String.format("<tr><td><b>%s</b></td><td>%s</td><td>%dº</td><td>%s</td></tr>",
                    a.getNome(), a.getMatricula(), a.getPeriodoAtual(), nomeCurso));
        }
        sb.append("</table></body></html>");
        JOptionPane.showMessageDialog(null, sb.toString(), "Alunos", JOptionPane.PLAIN_MESSAGE);
    }

    // helpers
    Professor selecionarProf(List<Professor> lista, String titulo) {
        Object[] opts = lista.stream()
                .map(p -> "[" + p.getId() + "] " + p.getNome() + " (" + p.getMatricula() + ")")
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, titulo, "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return null;
        return lista.get(List.of(opts).indexOf(sel));
    }

    Aluno selecionarAluno(List<Aluno> lista, String titulo) {
        Object[] opts = lista.stream()
                .map(a -> "[" + a.getId() + "] " + a.getNome() + " (" + a.getMatricula() + ")")
                .toArray();
        Object sel = JOptionPane.showInputDialog(null, titulo, "SGM",
                JOptionPane.PLAIN_MESSAGE, null, opts, opts[0]);
        if (sel == null) return null;
        return lista.get(List.of(opts).indexOf(sel));
    }
}
