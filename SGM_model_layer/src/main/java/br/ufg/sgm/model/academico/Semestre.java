package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.PeriodoEnum;
import java.util.Objects;

/**
 * Representa um período letivo de um curso.
 * Pertence a exatamente um Curso (composição — não existe sem ele).
 *
 * CORREÇÕES aplicadas:
 *  - Removidos calcularCargaHorariaTotal/Teorica/Pratica do diagrama original.
 *    Esses cálculos dependem de GradeCurricular e Disciplina, violando o SRP.
 *    A responsabilidade pertence ao GradeCurricularService e ao RelatorioService.
 *  - periodo: era String no modelo conceitual — substituído por PeriodoEnum.
 */
public class Semestre {

    private Long id;
    private int numero;
    private int ano;
    // [CORRIGIDO] era String no modelo conceitual — substituído por PeriodoEnum.
    private PeriodoEnum periodo;

    // ── Construtores ──────────────────────────────────────────────────────────

    public Semestre() {}

    public Semestre(int numero, int ano, PeriodoEnum periodo) {
        this.numero  = numero;
        this.ano     = ano;
        this.periodo = periodo;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getNumero() { return numero; }
    public void setNumero(int numero) { this.numero = numero; }

    public int getAno() { return ano; }
    public void setAno(int ano) { this.ano = ano; }

    public PeriodoEnum getPeriodo() { return periodo; }
    public void setPeriodo(PeriodoEnum periodo) { this.periodo = periodo; }

    // ── equals/hashCode: combinação de numero+ano+periodo identifica um semestre ─

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Semestre)) return false;
        Semestre semestre = (Semestre) o;
        return numero == semestre.numero
                && ano == semestre.ano
                && periodo == semestre.periodo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(numero, ano, periodo);
    }

    @Override
    public String toString() {
        return "Semestre{id=" + id + ", numero=" + numero + ", ano=" + ano
                + ", periodo=" + periodo + "}";
    }
}
