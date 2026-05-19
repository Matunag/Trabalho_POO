package br.ufg.sgm.model.academico;

import java.util.Objects;

/**
 * Classe de associação que representa o vínculo entre
 * uma Disciplina e um Semestre de um Curso.
 *
 * CORREÇÕES aplicadas:
 *  - Removido periodoSugerido: redundante com Semestre.numero ao qual
 *    GradeCurricular pertence por composição.
 *  - Multiplicidade com Disciplina: "1..*" → "1" (cada entrada
 *    referencia exatamente uma disciplina).
 *  - Relação com Semestre: agregação → composição (não existe sem semestre).
 *  - id : Long mantido para consistência com GradeCurricularDAO.delete(Long id).
 */
public class GradeCurricular {

    private Long id;

    // Cada entrada da grade pertence a exatamente um Semestre (composição).
    // A FK do semestre é armazenada aqui — Semestre não guarda lista de GradeCurricular.
    private Long semestreId;

    // Cada entrada referencia exatamente uma Disciplina (corrigido de 1..* para 1).
    private Long disciplinaId;

    // Razão de existir da classe: indica se é obrigatória ou optativa neste semestre.
    private boolean obrigatoria;

    // ── Construtores ──────────────────────────────────────────────────────────

    public GradeCurricular() {}

    public GradeCurricular(Long semestreId, Long disciplinaId, boolean obrigatoria) {
        this.semestreId   = semestreId;
        this.disciplinaId = disciplinaId;
        this.obrigatoria  = obrigatoria;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSemestreId() { return semestreId; }
    public void setSemestreId(Long semestreId) { this.semestreId = semestreId; }

    public Long getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(Long disciplinaId) { this.disciplinaId = disciplinaId; }

    public boolean isObrigatoria() { return obrigatoria; }
    public void setObrigatoria(boolean obrigatoria) { this.obrigatoria = obrigatoria; }

    // ── equals/hashCode: par (semestreId, disciplinaId) é único no domínio ───

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GradeCurricular)) return false;
        GradeCurricular that = (GradeCurricular) o;
        return Objects.equals(semestreId, that.semestreId)
                && Objects.equals(disciplinaId, that.disciplinaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(semestreId, disciplinaId);
    }

    @Override
    public String toString() {
        return "GradeCurricular{id=" + id
                + ", semestreId=" + semestreId
                + ", disciplinaId=" + disciplinaId
                + ", obrigatoria=" + obrigatoria + "}";
    }
}
