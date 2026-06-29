package br.ufg.sgm.model.enums;

/** Período letivo dentro do ano. */
public enum PeriodoEnum {
    PRIMEIRO("1º Semestre"),
    SEGUNDO("2º Semestre");

    private final String descricao;

    PeriodoEnum(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
