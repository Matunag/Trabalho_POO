package br.ufg.sgm.model.pessoa;


public class Coordenador extends Pessoa {

    private String matricula;
    private String departamento;


    public Coordenador() {}

    public Coordenador(String nome, String cpf, String email,
                       String matricula, String departamento) {
        super(nome, cpf, email);
        this.matricula    = matricula;
        this.departamento = departamento;
    }


    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
