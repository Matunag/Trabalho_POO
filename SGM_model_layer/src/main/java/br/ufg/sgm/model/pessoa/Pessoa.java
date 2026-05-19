package br.ufg.sgm.model.pessoa;

import java.util.Objects;

/**
 * Classe abstrata que centraliza os dados pessoais comuns a
 * Coordenador, Professor e Aluno.
 *
 * CORREÇÕES aplicadas em relação ao diagrama original:
 *  - id centralizado aqui para consistência com os DAOs (findById)
 *  - atributos mantidos como private (-); subclasses acessam via getters
 */
public abstract class Pessoa {

    // [CORRIGIDO] id centralizado na superclasse — herdado por todas as subclasses.
    // O diagrama original não tinha id em Pessoa, mas os DAOs já usavam findById(Long).
    private Long id;

    // [CORRIGIDO] visibilidade private (-), não protected (#).
    // Subclasses acessam via getters herdados — encapsulamento preservado.
    private String nome;
    private String cpf;
    private String email;

    // ── Construtores ──────────────────────────────────────────────────────────

    protected Pessoa() {}

    protected Pessoa(String nome, String cpf, String email) {
        this.nome  = nome;
        this.cpf   = cpf;
        this.email = email;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // ── equals / hashCode baseados em CPF (identificador único de domínio) ──

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pessoa)) return false;
        Pessoa pessoa = (Pessoa) o;
        return Objects.equals(cpf, pessoa.cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cpf);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id + ", nome='" + nome + "', cpf='" + cpf + "'}";
    }
}
