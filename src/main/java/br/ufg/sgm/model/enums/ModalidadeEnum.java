package br.ufg.sgm.model.enums;

/** Modalidade de oferta de um Curso. */
public enum ModalidadeEnum {
    PRESENCIAL("Presencial"),
    SEMIPRESENCIAL("Semipresencial"),
    EAD("EaD");

    private final String descricao;

    ModalidadeEnum(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
