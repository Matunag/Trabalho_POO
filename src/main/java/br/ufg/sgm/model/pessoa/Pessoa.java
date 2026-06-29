package br.ufg.sgm.model.pessoa;

import java.util.Objects;

/**
 * Classe abstrata que centraliza os dados pessoais comuns a
 * Coordenador, Professor e Aluno.
 * <p>
 * O campo {@code id} é gerado automaticamente por atributos estáticos
 * nas subclasses concretas (item G do trabalho).
 * </p>
 */
public abstract class Pessoa {

    /** Identificador único gerado pelas subclasses. */
    private long id;

    private String nome;
    private String cpf;
    private String email;

    protected Pessoa() {}

    protected Pessoa(long id, String nome, String cpf, String email) {
        this.id    = id;
        this.nome  = nome;
        this.cpf   = cpf;
        this.email = email;
    }

    public long getId()                { return id; }
    public void setId(long id)         { this.id = id; }

    public String getNome()            { return nome; }
    public void setNome(String nome)   { this.nome = nome; }

    public String getCpf()             { return cpf; }
    public void setCpf(String cpf)     { this.cpf = cpf; }

    public String getEmail()           { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pessoa)) return false;
        return Objects.equals(cpf, ((Pessoa) o).cpf);
    }

    @Override
    public int hashCode() { return Objects.hash(cpf); }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", nome='" + nome + "', cpf='" + cpf + "'}";
    }
}
