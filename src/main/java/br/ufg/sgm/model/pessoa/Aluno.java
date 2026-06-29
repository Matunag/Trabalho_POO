package br.ufg.sgm.model.pessoa;

/**
 * Discente vinculado a um Curso. Realiza e cancela matrículas em turmas.
 * O ID é gerado automaticamente de forma sequencial pelo atributo estático
 * {@code proximoId} (item G).
 */
public class Aluno extends Pessoa {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private String matricula;
    private int    periodoAtual;

    /** FK para o Curso ao qual o aluno pertence. */
    private long cursoId;

    public Aluno() {}

    /**
     * Cria um Aluno com ID gerado automaticamente.
     *
     * @param nome        nome completo
     * @param cpf         CPF único
     * @param email       e-mail de contato
     * @param matricula   número de matrícula acadêmica
     * @param periodoAtual período atual do aluno no curso
     * @param cursoId     ID do Curso ao qual pertence
     */
    public Aluno(String nome, String cpf, String email,
                 String matricula, int periodoAtual, long cursoId) {
        super(proximoId++, nome, cpf, email);
        this.matricula    = matricula;
        this.periodoAtual = periodoAtual;
        this.cursoId      = cursoId;
    }

    /** Atualiza o contador para garantir que o próximo ID seja maior que o carregado do BD. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    public String getMatricula()               { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public int getPeriodoAtual()                   { return periodoAtual; }
    public void setPeriodoAtual(int periodoAtual)   { this.periodoAtual = periodoAtual; }

    public long getCursoId()             { return cursoId; }
    public void setCursoId(long cursoId) { this.cursoId = cursoId; }
}
