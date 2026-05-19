package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.StatusTurmaEnum;
import java.util.Objects;

public class Turma {

    private Long id;
    private String codigo;
    private int vagas;
    private String horario;
    private String sala;

    private StatusTurmaEnum status;

    private Long disciplinaId;
    private Long semestreId;
    private Long professorId;


    public Turma() {}

    public Turma(String codigo, int vagas, String horario, String sala,
                 Long disciplinaId, Long semestreId, Long professorId) {
        this.codigo       = codigo;
        this.vagas        = vagas;
        this.horario      = horario;
        this.sala         = sala;
        this.disciplinaId = disciplinaId;
        this.semestreId   = semestreId;
        this.professorId  = professorId;
        this.status       = StatusTurmaEnum.ABERTA;
    }


    public int getVagasDisponiveis(int matriculasAtivas) {
        return Math.max(0, vagas - matriculasAtivas);
    }

    public boolean temVaga(int matriculasAtivas) {
        return getVagasDisponiveis(matriculasAtivas) > 0;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public int getVagas() { return vagas; }
    public void setVagas(int vagas) { this.vagas = vagas; }

    public String getHorario() { return horario; }
    public void setHorario(String horario) { this.horario = horario; }

    public String getSala() { return sala; }
    public void setSala(String sala) { this.sala = sala; }

    public StatusTurmaEnum getStatus() { return status; }
    public void setStatus(StatusTurmaEnum status) { this.status = status; }

    public Long getDisciplinaId() { return disciplinaId; }
    public void setDisciplinaId(Long disciplinaId) { this.disciplinaId = disciplinaId; }

    public Long getSemestreId() { return semestreId; }
    public void setSemestreId(Long semestreId) { this.semestreId = semestreId; }

    public Long getProfessorId() { return professorId; }
    public void setProfessorId(Long professorId) { this.professorId = professorId; }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Turma)) return false;
        Turma turma = (Turma) o;
        return Objects.equals(codigo, turma.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "Turma{id=" + id + ", codigo='" + codigo + "', vagas=" + vagas
                + ", status=" + status + "}";
    }
}
