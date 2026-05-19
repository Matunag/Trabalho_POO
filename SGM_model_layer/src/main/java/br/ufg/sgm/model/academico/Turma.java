package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.StatusTurmaEnum;
import java.util.Objects;

/**
 * Oferta concreta de uma Disciplina em um Semestre, ministrada por um Professor.
 * É o elemento ao qual os Alunos se matriculam.
 *
 * CORREÇÕES aplicadas:
 *  - Adicionado status : StatusTurmaEnum — necessário para TurmaService.fecharTurma().
 *    O diagrama original não tinha campo de status, tornando fecharTurma() sem suporte.
 *  - getVagasDisponiveis e temVaga recebem matriculasAtivas como parâmetro externo,
 *    evitando dependência oculta em Matricula. Quem chama (TurmaService) busca o count
 *    via MatriculaDAO e repassa — a entidade permanece pura e testável.
 *  - Turma guarda os IDs de Disciplina, Semestre e Professor (é a "dona" das FKs),
 *    alinhado com a navegabilidade invertida corrigida no Diagrama 1.
 */
public class Turma {

    private Long id;
    private String codigo;
    private int vagas;
    private String horario;
    private String sala;

    // [NOVO] Necessário para suportar fecharTurma() no TurmaService.
    private StatusTurmaEnum status;

    // Turma guarda as FKs (navegabilidade corrigida no Diagrama 1 revisado).
    private Long disciplinaId;
    private Long semestreId;
    private Long professorId;

    // ── Construtores ──────────────────────────────────────────────────────────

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
        // Turma começa ABERTA ao ser criada.
        this.status       = StatusTurmaEnum.ABERTA;
    }

    // ── Métodos de domínio ────────────────────────────────────────────────────

    /**
     * Retorna o número de vagas disponíveis.
     *
     * [CORRIGIDO] Recebe matriculasAtivas como parâmetro externo —
     * evita dependência oculta em Matricula dentro da entidade.
     * TurmaService chama MatriculaDAO para obter o count e repassa aqui.
     *
     * @param matriculasAtivas quantidade de matrículas com status ATIVA na turma
     * @return número de vagas disponíveis (nunca negativo)
     */
    public int getVagasDisponiveis(int matriculasAtivas) {
        return Math.max(0, vagas - matriculasAtivas);
    }

    /**
     * Verifica se há pelo menos uma vaga disponível.
     *
     * @param matriculasAtivas quantidade de matrículas com status ATIVA na turma
     * @return true se houver vaga disponível
     */
    public boolean temVaga(int matriculasAtivas) {
        return getVagasDisponiveis(matriculasAtivas) > 0;
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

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

    // ── equals/hashCode baseados no código de negócio (único) ────────────────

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
