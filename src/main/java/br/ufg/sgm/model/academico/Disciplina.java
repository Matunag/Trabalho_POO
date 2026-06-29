package br.ufg.sgm.model.academico;

import java.util.Objects;

/**
 * Unidade de ensino com carga horária dividida em teórica, prática e a distância.
 * Pode ter relações de pré-requisito com outras disciplinas.
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Disciplina {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private long   id;
    private String codigo;
    private String nome;
    private int    chTeorica;
    private int    chPratica;
    private int    chDistancia;

    public Disciplina() {}

    /**
     * Cria uma Disciplina com ID gerado automaticamente.
     *
     * @param codigo      código único da disciplina
     * @param nome        nome da disciplina
     * @param chTeorica   carga horária teórica em horas
     * @param chPratica   carga horária prática em horas
     * @param chDistancia carga horária a distância em horas
     */
    public Disciplina(String codigo, String nome,
                      int chTeorica, int chPratica, int chDistancia) {
        this.id          = proximoId++;
        this.codigo      = codigo;
        this.nome        = nome;
        this.chTeorica   = chTeorica;
        this.chPratica   = chPratica;
        this.chDistancia = chDistancia;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    /** Retorna a carga horária total (teórica + prática + distância). */
    public int getChTotal() { return chTeorica + chPratica + chDistancia; }

    public long getId()                { return id; }
    public void setId(long id)         { this.id = id; }

    public String getCodigo()          { return codigo; }
    public void setCodigo(String c)    { this.codigo = c; }

    public String getNome()            { return nome; }
    public void setNome(String nome)   { this.nome = nome; }

    public int getChTeorica()              { return chTeorica; }
    public void setChTeorica(int ch)       { this.chTeorica = ch; }

    public int getChPratica()              { return chPratica; }
    public void setChPratica(int ch)       { this.chPratica = ch; }

    public int getChDistancia()            { return chDistancia; }
    public void setChDistancia(int ch)     { this.chDistancia = ch; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Disciplina d)) return false;
        return Objects.equals(codigo, d.codigo);
    }

    @Override
    public int hashCode() { return Objects.hash(codigo); }

    @Override
    public String toString() {
        return "Disciplina{id=" + id + ", codigo='" + codigo + "', nome='" + nome
                + "', chTotal=" + getChTotal() + "}";
    }
}
