package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import java.time.LocalDate;
import java.util.Objects;


public class Matricula {

    private Long id;
    private LocalDate dataMatricula;
    private StatusMatriculaEnum status;

    private Double notaFinal;
    private Double frequencia;

    private Long alunoId;
    private Long turmaId;


    public Matricula() {}

    public Matricula(Long alunoId, Long turmaId) {
        this.alunoId       = alunoId;
        this.turmaId       = turmaId;
        this.dataMatricula = LocalDate.now();
        this.status        = StatusMatriculaEnum.ATIVA;
    }


    public void concluir(double notaFinal, double frequencia) {
        if (this.status != StatusMatriculaEnum.ATIVA) {
            throw new IllegalStateException(
                "Não é possível concluir uma matrícula com status: " + this.status
            );
        }
        this.notaFinal  = notaFinal;
        this.frequencia = frequencia;
        this.status     = StatusMatriculaEnum.CONCLUIDA;
    }


    public void cancelar() {
        if (this.status != StatusMatriculaEnum.ATIVA) {
            throw new IllegalStateException(
                "Não é possível cancelar uma matrícula com status: " + this.status
            );
        }
        this.status = StatusMatriculaEnum.CANCELADA;
    }


    public boolean isAprovado() {
        if (this.status != StatusMatriculaEnum.CONCLUIDA) {
            throw new IllegalStateException(
                "Matrícula ainda não concluída — aprovação não pode ser determinada."
            );
        }
        return notaFinal >= 5.0 && frequencia >= 75.0;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDate dataMatricula) { this.dataMatricula = dataMatricula; }

    public StatusMatriculaEnum getStatus() { return status; }

    public void setStatus(StatusMatriculaEnum status) { this.status = status; }

    public Double getNotaFinal() { return notaFinal; }
    public void setNotaFinal(Double notaFinal) { this.notaFinal = notaFinal; }

    public Double getFrequencia() { return frequencia; }
    public void setFrequencia(Double frequencia) { this.frequencia = frequencia; }

    public Long getAlunoId() { return alunoId; }
    public void setAlunoId(Long alunoId) { this.alunoId = alunoId; }

    public Long getTurmaId() { return turmaId; }
    public void setTurmaId(Long turmaId) { this.turmaId = turmaId; }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matricula)) return false;
        Matricula that = (Matricula) o;
        return Objects.equals(alunoId, that.alunoId)
                && Objects.equals(turmaId, that.turmaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alunoId, turmaId);
    }

    @Override
    public String toString() {
        return "Matricula{id=" + id + ", alunoId=" + alunoId
                + ", turmaId=" + turmaId + ", status=" + status + "}";
    }
}
