package br.ufg.sgm.model.academico;

import java.util.Objects;

public class GradeCurricular {

    private Long id;

    private Long semestreId;

    private Long disciplinaId;

    private boolean obrigatoria;


    public GradeCurricular() {}

    public GradeCurricular(Long semestreId, Long disciplinaId, boolean obrigatoria) {
        this.semestreId   = semestreId;
        this.disciplinaId = disciplinaId;
        this.obrigatoria  = obrigatoria;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getSemestreId() { return semestreId; }
    public void setSemestreId(Long semestreId) { this.semestreId = semestreId; }

    public Long getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(Long disciplinaId) { this.disciplinaId = disciplinaId; }

    public boolean isObrigatoria() { return obrigatoria; }
    public void setObrigatoria(boolean obrigatoria) { this.obrigatoria = obrigatoria; }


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
