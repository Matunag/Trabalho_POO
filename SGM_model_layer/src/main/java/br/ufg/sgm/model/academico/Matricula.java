package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe de associação entre Aluno e Turma.
 * Registra o estado da matrícula, nota final e frequência.
 *
 * CORREÇÕES aplicadas:
 *  - Adicionado concluir(notaFinal, frequencia): encapsula a transição de estado
 *    para CONCLUIDA de forma atômica. Garante que notaFinal e frequencia só sejam
 *    atribuídos junto com a mudança de status, impedindo estados inconsistentes
 *    (ex.: matrícula ATIVA com nota preenchida).
 *  - dataMatricula: Date → LocalDate (tipo mais preciso da API java.time).
 *  - notaFinal e frequencia como Double (wrapper) — permitem null enquanto ATIVA.
 *  - Matricula guarda os IDs de Aluno e Turma (é a classe de associação com FKs).
 */
public class Matricula {

    private Long id;
    private LocalDate dataMatricula;
    private StatusMatriculaEnum status;

    // Double (wrapper) é correto: permanece null enquanto matrícula está ATIVA.
    // Só recebe valor ao chamar concluir().
    private Double notaFinal;
    private Double frequencia;

    // Matricula guarda as FKs (navegabilidade corrigida no Diagrama 1 revisado).
    private Long alunoId;
    private Long turmaId;

    // ── Construtores ──────────────────────────────────────────────────────────

    public Matricula() {}

    public Matricula(Long alunoId, Long turmaId) {
        this.alunoId       = alunoId;
        this.turmaId       = turmaId;
        this.dataMatricula = LocalDate.now();
        this.status        = StatusMatriculaEnum.ATIVA;
        // notaFinal e frequencia são null intencionalmente: ainda não avaliado.
    }

    // ── Métodos de domínio ────────────────────────────────────────────────────

    /**
     * Encapsula a transição de estado para CONCLUIDA.
     *
     * [NOVO] Garante que notaFinal e frequencia sejam atribuídos
     * atomicamente junto com a mudança de status. Sem esse método,
     * qualquer código poderia setar notaFinal em uma matrícula ATIVA,
     * criando um estado inválido no domínio.
     *
     * @param notaFinal  nota obtida pelo aluno (0.0 a 10.0)
     * @param frequencia percentual de presença (0.0 a 100.0)
     * @throws IllegalStateException se a matrícula não estiver ATIVA
     */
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

    /**
     * Cancela a matrícula.
     * Apenas matrículas ATIVAS podem ser canceladas.
     *
     * @throws IllegalStateException se a matrícula não estiver ATIVA
     */
    public void cancelar() {
        if (this.status != StatusMatriculaEnum.ATIVA) {
            throw new IllegalStateException(
                "Não é possível cancelar uma matrícula com status: " + this.status
            );
        }
        this.status = StatusMatriculaEnum.CANCELADA;
    }

    /**
     * Indica se o aluno foi aprovado nesta matrícula.
     * Convenção: nota >= 5.0 e frequência >= 75.0.
     *
     * @throws IllegalStateException se a matrícula ainda não foi concluída
     */
    public boolean isAprovado() {
        if (this.status != StatusMatriculaEnum.CONCLUIDA) {
            throw new IllegalStateException(
                "Matrícula ainda não concluída — aprovação não pode ser determinada."
            );
        }
        return notaFinal >= 5.0 && frequencia >= 75.0;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getDataMatricula() { return dataMatricula; }
    public void setDataMatricula(LocalDate dataMatricula) { this.dataMatricula = dataMatricula; }

    public StatusMatriculaEnum getStatus() { return status; }
    // Setter de status mantido para uso pelo DAO ao reconstruir objetos do banco.
    // A transição de negócio deve sempre usar concluir() ou cancelar().
    public void setStatus(StatusMatriculaEnum status) { this.status = status; }

    public Double getNotaFinal() { return notaFinal; }
    public void setNotaFinal(Double notaFinal) { this.notaFinal = notaFinal; }

    public Double getFrequencia() { return frequencia; }
    public void setFrequencia(Double frequencia) { this.frequencia = frequencia; }

    public Long getAlunoId() { return alunoId; }
    public void setAlunoId(Long alunoId) { this.alunoId = alunoId; }

    public Long getTurmaId() { return turmaId; }
    public void setTurmaId(Long turmaId) { this.turmaId = turmaId; }

    // ── equals/hashCode: par (alunoId, turmaId) identifica a matrícula ───────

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
