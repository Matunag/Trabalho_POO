package br.ufg.sgm.model.enums;

public enum ModalidadeEnum {
    PRESENCIAL("Presencial"),
    SEMIPRESENCIAL("Semipresencial"),
    EAD("EaD");

    private final String descricao;

    ModalidadeEnum(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
