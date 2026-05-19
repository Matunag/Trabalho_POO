package br.ufg.sgm.model.enums;

public enum StatusTurmaEnum {
    ABERTA("Aberta"),
    FECHADA("Fechada");

    private final String descricao;

    StatusTurmaEnum(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
