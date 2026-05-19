package br.ufg.sgm.model.pessoa;

/**
 * Especialização de Pessoa que representa o gestor acadêmico.
 *
 * NOTA: Coordenador é o ator principal do sistema — opera todos os
 * serviços via interface de usuário. Não possui associações diretas
 * com outras entidades do domínio (não navega para Curso, Turma etc.).
 * Essa decisão está documentada no Diagrama 1 revisado.
 */
public class Coordenador extends Pessoa {

    private String matricula;
    private String departamento;

    // ── Construtores ──────────────────────────────────────────────────────────

    public Coordenador() {}

    public Coordenador(String nome, String cpf, String email,
                       String matricula, String departamento) {
        super(nome, cpf, email);
        this.matricula    = matricula;
        this.departamento = departamento;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
}
