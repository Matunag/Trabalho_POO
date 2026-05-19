package br.ufg.sgm.model.pessoa;

/**
 * Especialização de Pessoa que representa o discente
 * matriculado em um curso.
 */
public class Aluno extends Pessoa {

    private String matricula;
    // periodoAtual é atualizado pelo AlunoService conforme o aluno avança.
    private int periodoAtual;

    // ── Construtores ──────────────────────────────────────────────────────────

    public Aluno() {}

    public Aluno(String nome, String cpf, String email,
                 String matricula, int periodoAtual) {
        super(nome, cpf, email);
        this.matricula    = matricula;
        this.periodoAtual = periodoAtual;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public int getPeriodoAtual() { return periodoAtual; }
    public void setPeriodoAtual(int periodoAtual) { this.periodoAtual = periodoAtual; }
}
