package br.ufg.sgm.model.enums;

/** Ciclo de vida de uma Matrícula. */
public enum StatusMatriculaEnum {
    ATIVA("Ativa"),
    CANCELADA("Cancelada"),
    CONCLUIDA("Concluída");

    private final String descricao;

    StatusMatriculaEnum(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
