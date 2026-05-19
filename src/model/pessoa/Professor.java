package br.ufg.sgm.model.pessoa;

import br.ufg.sgm.model.enums.TitulacaoEnum;

public class Professor extends Pessoa {

    private String matricula;

    private TitulacaoEnum titulacao;
    private String departamento;


    public Professor() {}

    public Professor(String nome, String cpf, String email,
                     String matricula, TitulacaoEnum titulacao, String departamento) {
        super(nome, cpf, email);
        this.matricula    = matricula;
        this.titulacao    = titulacao;
        this.departamento = departamento;
    }


    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public TitulacaoEnum getTitulacao() { return titulacao; }
    public void setTitulacao(TitulacaoEnum titulacao) { this.titulacao = titulacao; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
