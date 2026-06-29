package br.ufg.sgm.ui;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.service.DadosDemoService;
import br.ufg.sgm.util.ConexaoBD;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

/**
 * Ponto de entrada da aplicação SGM.
 * Menu principal em lista vertical — evita o problema de botões em linha.
 */
public class MainMenu {

    private static final CursoUI          cursoUI      = new CursoUI();
    private static final DisciplinaUI     disciplinaUI = new DisciplinaUI();
    private static final PessoaUI         pessoaUI     = new PessoaUI();
    private static final TurmaUI          turmaUI      = new TurmaUI();
    private static final MatriculaUI      matriculaUI  = new MatriculaUI();
    private static final RelatorioUI      relatorioUI  = new RelatorioUI();
    private static final DadosDemoService dadosDemo    = new DadosDemoService();

    private static final String[] ITENS = {
        "1 — Gerenciar Cursos",
        "2 — Gerenciar Semestres",
        "3 — Gerenciar Disciplinas",
        "4 — Gerenciar Professores",
        "5 — Gerenciar Alunos",
        "6 — Gerenciar Turmas",
        "7 — Matrículas",
        "8 — Relatórios",
        "9 — Carregar Dados Demo",
        "0 — Sair"
    };

    public static void main(String[] args) {
        try {
            ConexaoBD.inicializarBanco();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Erro ao inicializar banco de dados:\n" + e.getMessage(),
                    "Erro Fatal", JOptionPane.ERROR_MESSAGE);
            return;
        }

        while (true) {
            int escolha = mostrarMenu();
            if (escolha < 0 || escolha == ITENS.length - 1) break;

            try {
                switch (escolha) {
                    case 0 -> cursoUI.menu();
                    case 1 -> cursoUI.menuSemestres();
                    case 2 -> disciplinaUI.menu();
                    case 3 -> pessoaUI.menuProfessores();
                    case 4 -> pessoaUI.menuAlunos();
                    case 5 -> turmaUI.menu();
                    case 6 -> matriculaUI.menu();
                    case 7 -> relatorioUI.menu();
                    case 8 -> carregarDadosDemo();
                }
            } catch (SgmException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(),
                        "Atenção", JOptionPane.WARNING_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null,
                        "Erro inesperado: " + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }

        ConexaoBD.fechar();
        JOptionPane.showMessageDialog(null, "Sistema encerrado. Até logo!",
                "SGM", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Exibe o menu principal como lista vertical e retorna o índice selecionado. */
    private static int mostrarMenu() {
        JList<String> lista = new JList<>(ITENS);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setSelectedIndex(0);
        lista.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lista.setFixedCellHeight(32);
        lista.setBackground(new Color(250, 250, 250));
        lista.setSelectionBackground(new Color(60, 120, 200));
        lista.setSelectionForeground(Color.WHITE);
        lista.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));

        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(300, ITENS.length * 32 + 8));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));

        JLabel titulo = new JLabel(
                "<html><div style='padding:6px 0'>" +
                "<b style='font-size:13px'>SGM — Sistema de Gerenciamento Matricial</b><br>" +
                "<span style='color:#555'>Selecione um módulo e clique em OK</span>" +
                "</div></html>");

        JPanel painel = new JPanel(new BorderLayout(0, 8));
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(scroll, BorderLayout.CENTER);

        // Duplo clique equivale a OK
        final int[] resultado = {-1};
        lista.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    resultado[0] = lista.getSelectedIndex();
                    SwingUtilities.getWindowAncestor(lista).dispose();
                }
            }
        });

        int status = JOptionPane.showConfirmDialog(
                null, painel, "SGM — Menu Principal",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resultado[0] >= 0) return resultado[0]; // duplo clique
        if (status == JOptionPane.OK_OPTION) return lista.getSelectedIndex();
        return -1; // cancelado / fechado
    }

    private static void carregarDadosDemo() {
        int conf = JOptionPane.showConfirmDialog(null,
                "<html><b>Atenção!</b><br><br>" +
                "Esta ação irá <b>apagar todos os dados atuais</b> e substituir<br>" +
                "por um conjunto de dados de demonstração com:<br><br>" +
                "• 1 curso (Ciência da Computação)<br>" +
                "• 4 semestres, 8 disciplinas, 5 pré-requisitos<br>" +
                "• Grade curricular completa (8 vínculos)<br>" +
                "• 3 professores, 3 alunos, 5 turmas<br>" +
                "• 8 matrículas (ativa, aprovada, reprovada e cancelada)<br><br>" +
                "Deseja continuar?</html>",
                "Carregar Dados Demo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (conf != JOptionPane.YES_OPTION) return;

        dadosDemo.popularDadosDemo();

        JOptionPane.showMessageDialog(null,
                "<html><b>Dados de demonstração carregados com sucesso!</b><br><br>" +
                "Explore os módulos para ver:<br>" +
                "• <b>Disciplinas → Pré-requisitos:</b> cadeia CC001→CC002→CC003/CC004→CC005→CC007<br>" +
                "• <b>Disciplinas → Grade Curricular:</b> 4 semestres populados<br>" +
                "• <b>Matrículas → por Aluno:</b> histórico de Maria, João e Lucas<br>" +
                "• <b>Relatórios:</b> grade e carga horária completas</html>",
                "Sucesso", JOptionPane.INFORMATION_MESSAGE);
    }
}
