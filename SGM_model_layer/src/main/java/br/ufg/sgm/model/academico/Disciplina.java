package br.ufg.sgm.model.academico;

import java.util.Objects;

/**
 * Unidade de ensino com carga horária dividida em teórica, prática e EaD.
 * Pode possuir pré-requisitos (autoassociação gerenciada pelo DisciplinaDAO).
 */
public class Disciplina {

    private Long id;
    private String codigo;
    private String nome;
    private int chTeorica;
    private int chPratica;
    private int chDistancia;

    // ── Construtores ──────────────────────────────────────────────────────────

    public Disciplina() {}

    public Disciplina(String codigo, String nome,
                      int chTeorica, int chPratica, int chDistancia) {
        this.codigo      = codigo;
        this.nome        = nome;
        this.chTeorica   = chTeorica;
        this.chPratica   = chPratica;
        this.chDistancia = chDistancia;
    }

    // ── Método de domínio ─────────────────────────────────────────────────────

    /**
     * Retorna a carga horária total da disciplina.
     *
     * Cálculo local puro — sem dependências externas.
     * Correto na entidade: usa apenas seus próprios atributos.
     */
    public int getChTotal() {
        return chTeorica + chPratica + chDistancia;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getChTeorica() { return chTeorica; }
    public void setChTeorica(int chTeorica) { this.chTeorica = chTeorica; }

    public int getChPratica() { return chPratica; }
    public void setChPratica(int chPratica) { this.chPratica = chPratica; }

    public int getChDistancia() { return chDistancia; }
    public void setChDistancia(int chDistancia) { this.chDistancia = chDistancia; }

    // ── equals/hashCode baseados no código de negócio (único) ────────────────

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Disciplina)) return false;
        Disciplina that = (Disciplina) o;
        return Objects.equals(codigo, that.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "Disciplina{id=" + id + ", codigo='" + codigo + "', nome='" + nome
                + "', chTotal=" + getChTotal() + "}";
    }
}
