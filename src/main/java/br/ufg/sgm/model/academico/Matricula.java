package br.ufg.sgm.model.academico;

import br.ufg.sgm.exception.SgmException;
import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe de associação que representa o vínculo entre um Aluno e uma Turma.
 * Registra o histórico acadêmico: nota final e frequência.
 * <p>
 * Matrículas não são deletadas fisicamente — apenas canceladas via mudança
 * de status, preservando o histórico do aluno.
 * </p>
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Matricula {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private long               id;
    private LocalDate          dataMatricula;
    private StatusMatriculaEnum status;

    /** Null enquanto a matrícula está ATIVA — preenchido ao concluir. */
    private Double notaFinal;
    /** Null enquanto a matrícula está ATIVA — preenchido ao concluir. */
    private Double frequencia;

    private long alunoId;
    private long turmaId;

    public Matricula() {}

    /**
     * Cria uma Matrícula com ID gerado automaticamente, status ATIVA e data de hoje.
     *
     * @param alunoId ID do Aluno
     * @param turmaId ID da Turma
     */
    public Matricula(long alunoId, long turmaId) {
        this.id            = proximoId++;
        this.alunoId       = alunoId;
        this.turmaId       = turmaId;
        this.dataMatricula = LocalDate.now();
        this.status        = StatusMatriculaEnum.ATIVA;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    /**
     * Conclui a matrícula registrando nota e frequência atomicamente.
     * Lança {@link IllegalStateException} se o status não for ATIVA.
     */
    public void concluir(double notaFinal, double frequencia) {
        if (this.status != StatusMatriculaEnum.ATIVA)
            throw new SgmException(
                    "Não é possível concluir uma matrícula com status: " + this.status);
        this.notaFinal  = notaFinal;
        this.frequencia = frequencia;
        this.status     = StatusMatriculaEnum.CONCLUIDA;
    }

    /**
     * Cancela a matrícula.
     * Lança {@link SgmException} se o status não for ATIVA.
     */
    public void cancelar() {
        if (this.status != StatusMatriculaEnum.ATIVA)
            throw new SgmException(
                    "Não é possível cancelar uma matrícula com status: " + this.status);
        this.status = StatusMatriculaEnum.CANCELADA;
    }

    /**
     * Indica se o aluno foi aprovado (nota ≥ 5,0 e frequência ≥ 75%).
     * Lança {@link SgmException} se a matrícula não estiver CONCLUIDA.
     */
    public boolean isAprovado() {
        if (this.status != StatusMatriculaEnum.CONCLUIDA)
            throw new SgmException(
                    "Matrícula ainda não concluída — aprovação não pode ser determinada.");
        return notaFinal >= 5.0 && frequencia >= 75.0;
    }

    public long getId()                               { return id; }
    public void setId(long id)                        { this.id = id; }

    public LocalDate getDataMatricula()               { return dataMatricula; }
    public void setDataMatricula(LocalDate d)         { this.dataMatricula = d; }

    public StatusMatriculaEnum getStatus()            { return status; }
    public void setStatus(StatusMatriculaEnum status) { this.status = status; }

    public Double getNotaFinal()                      { return notaFinal; }
    public void setNotaFinal(Double notaFinal)        { this.notaFinal = notaFinal; }

    public Double getFrequencia()                     { return frequencia; }
    public void setFrequencia(Double frequencia)      { this.frequencia = frequencia; }

    public long getAlunoId()                          { return alunoId; }
    public void setAlunoId(long alunoId)              { this.alunoId = alunoId; }

    public long getTurmaId()                          { return turmaId; }
    public void setTurmaId(long turmaId)              { this.turmaId = turmaId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matricula m)) return false;
        return alunoId == m.alunoId && turmaId == m.turmaId;
    }

    @Override
    public int hashCode() { return Objects.hash(alunoId, turmaId); }

    @Override
    public String toString() {
        return "Matricula{id=" + id + ", alunoId=" + alunoId
                + ", turmaId=" + turmaId + ", status=" + status + "}";
    }
}
