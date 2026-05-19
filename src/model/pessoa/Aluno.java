package br.ufg.sgm.model.pessoa;

public class Aluno extends Pessoa {

    private String matricula;
    private int periodoAtual;


    public Aluno() {}

    public Aluno(String nome, String cpf, String email,
                 String matricula, int periodoAtual) {
        super(nome, cpf, email);
        this.matricula    = matricula;
        this.periodoAtual = periodoAtual;
    }


    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public int getPeriodoAtual() { return periodoAtual; }
    public void setPeriodoAtual(int periodoAtual) { this.periodoAtual = periodoAtual; }
}
