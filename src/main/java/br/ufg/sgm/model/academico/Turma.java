package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.StatusTurmaEnum;
import java.util.Objects;

// Convenience constructor without horario/sala is provided for the UI layer.

/**
 * Oferta concreta de uma Disciplina em um Semestre, ministrada por um Professor.
 * É o elemento ao qual os Alunos se matriculam.
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Turma {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private long           id;
    private String         codigo;
    private int            vagas;
    private String         horario;
    private String         sala;
    private StatusTurmaEnum status;

    private long disciplinaId;
    private long semestreId;
    private long professorId;

    public Turma() {}

    /**
     * Cria uma Turma com ID gerado automaticamente e status inicial ABERTA.
     *
     * @param codigo       código único da turma
     * @param vagas        número máximo de alunos
     * @param horario      dias e horários das aulas
     * @param sala         local onde as aulas ocorrem
     * @param disciplinaId ID da Disciplina ofertada
     * @param semestreId   ID do Semestre em que ocorre
     * @param professorId  ID do Professor responsável
     */
    public Turma(String codigo, int vagas, String horario, String sala,
                 long disciplinaId, long semestreId, long professorId) {
        this.id           = proximoId++;
        this.codigo       = codigo;
        this.vagas        = vagas;
        this.horario      = horario;
        this.sala         = sala;
        this.disciplinaId = disciplinaId;
        this.semestreId   = semestreId;
        this.professorId  = professorId;
        this.status       = StatusTurmaEnum.ABERTA;
    }

    /** Convenience constructor — horario e sala ficam nulos (podem ser editados depois). */
    public Turma(String codigo, long disciplinaId, long professorId, long semestreId, int vagas) {
        this(codigo, vagas, null, null, disciplinaId, semestreId, professorId);
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    /**
     * Retorna o número de vagas ainda disponíveis.
     *
     * @param matriculasAtivas contagem de matrículas ativas na turma (fornecida pelo serviço)
     */
    public int getVagasDisponiveis(int matriculasAtivas) {
        return Math.max(0, vagas - matriculasAtivas);
    }

    /**
     * Verifica se ainda há vagas disponíveis.
     *
     * @param matriculasAtivas contagem de matrículas ativas na turma
     */
    public boolean temVaga(int matriculasAtivas) {
        return getVagasDisponiveis(matriculasAtivas) > 0;
    }

    public long getId()                              { return id; }
    public void setId(long id)                       { this.id = id; }

    public String getCodigo()                        { return codigo; }
    public void setCodigo(String codigo)             { this.codigo = codigo; }

    public int getVagas()                            { return vagas; }
    public void setVagas(int vagas)                  { this.vagas = vagas; }

    public String getHorario()                       { return horario; }
    public void setHorario(String horario)           { this.horario = horario; }

    public String getSala()                          { return sala; }
    public void setSala(String sala)                 { this.sala = sala; }

    public StatusTurmaEnum getStatus()               { return status; }
    public void setStatus(StatusTurmaEnum status)    { this.status = status; }

    public long getDisciplinaId()                        { return disciplinaId; }
    public void setDisciplinaId(long disciplinaId)       { this.disciplinaId = disciplinaId; }

    public long getSemestreId()                      { return semestreId; }
    public void setSemestreId(long semestreId)       { this.semestreId = semestreId; }

    public long getProfessorId()                     { return professorId; }
    public void setProfessorId(long professorId)     { this.professorId = professorId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Turma t)) return false;
        return Objects.equals(codigo, t.codigo);
    }

    @Override
    public int hashCode() { return Objects.hash(codigo); }

    @Override
    public String toString() {
        return "Turma{id=" + id + ", codigo='" + codigo + "', vagas=" + vagas
                + ", status=" + status + "}";
    }
}
