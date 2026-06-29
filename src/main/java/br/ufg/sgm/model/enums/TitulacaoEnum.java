package br.ufg.sgm.model.enums;

/** Nível de titulação acadêmica de um Professor. */
public enum TitulacaoEnum {
    GRADUACAO("Graduação"),
    ESPECIALIZACAO("Especialização"),
    MESTRADO("Mestrado"),
    DOUTORADO("Doutorado");

    private final String descricao;

    TitulacaoEnum(String descricao) { this.descricao = descricao; }

    public String getDescricao() { return descricao; }
}
