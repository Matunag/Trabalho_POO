package br.ufg.sgm.model.enums;

/** Estado operacional de uma Turma. */
public enum StatusTurmaEnum {
    ABERTA("Aberta"),
    FECHADA("Fechada");

    private final String descricao;

    StatusTurmaEnum(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
