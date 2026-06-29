package br.ufg.sgm.model.academico;

import java.util.Objects;

/**
 * Classe de associação que vincula uma Disciplina a um Semestre de um Curso,
 * indicando se a disciplina é obrigatória ou optativa naquele período.
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class GradeCurricular {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private long    id;
    private long    semestreId;
    private long    disciplinaId;
    private boolean obrigatoria;

    public GradeCurricular() {}

    /**
     * Cria uma entrada de grade com ID gerado automaticamente.
     *
     * @param semestreId   ID do Semestre ao qual pertence
     * @param disciplinaId ID da Disciplina vinculada
     * @param obrigatoria  true se a disciplina é obrigatória no semestre
     */
    public GradeCurricular(long semestreId, long disciplinaId, boolean obrigatoria) {
        this.id           = proximoId++;
        this.semestreId   = semestreId;
        this.disciplinaId = disciplinaId;
        this.obrigatoria  = obrigatoria;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    public long getId()                      { return id; }
    public void setId(long id)               { this.id = id; }

    public long getSemestreId()                  { return semestreId; }
    public void setSemestreId(long semestreId)   { this.semestreId = semestreId; }

    public long getDisciplinaId()                    { return disciplinaId; }
    public void setDisciplinaId(long disciplinaId)   { this.disciplinaId = disciplinaId; }

    public boolean isObrigatoria()                   { return obrigatoria; }
    public void setObrigatoria(boolean obrigatoria)  { this.obrigatoria = obrigatoria; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GradeCurricular g)) return false;
        return semestreId == g.semestreId && disciplinaId == g.disciplinaId;
    }

    @Override
    public int hashCode() { return Objects.hash(semestreId, disciplinaId); }

    @Override
    public String toString() {
        return "GradeCurricular{id=" + id + ", semestreId=" + semestreId
                + ", disciplinaId=" + disciplinaId + ", obrigatoria=" + obrigatoria + "}";
    }
}
