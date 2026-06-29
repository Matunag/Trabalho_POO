package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.PeriodoEnum;
import java.util.Objects;

/**
 * Período letivo pertencente a um Curso.
 * Não existe fora do contexto de um Curso (composição).
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Semestre {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private long       id;
    private int        numero;
    private int        ano;
    private PeriodoEnum periodo;

    /** FK para o Curso ao qual este semestre pertence. */
    private long cursoId;

    public Semestre() {}

    /**
     * Cria um Semestre com ID gerado automaticamente.
     *
     * @param numero  número do semestre dentro do curso (1, 2, 3...)
     * @param ano     ano letivo de referência
     * @param periodo primeiro ou segundo semestre do ano
     * @param cursoId ID do Curso ao qual pertence
     */
    public Semestre(int numero, int ano, PeriodoEnum periodo, long cursoId) {
        this.id      = proximoId++;
        this.numero  = numero;
        this.ano     = ano;
        this.periodo = periodo;
        this.cursoId = cursoId;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    public long getId()                { return id; }
    public void setId(long id)         { this.id = id; }

    public int getNumero()             { return numero; }
    public void setNumero(int numero)  { this.numero = numero; }

    public int getAno()                { return ano; }
    public void setAno(int ano)        { this.ano = ano; }

    public PeriodoEnum getPeriodo()               { return periodo; }
    public void setPeriodo(PeriodoEnum periodo)   { this.periodo = periodo; }

    public long getCursoId()             { return cursoId; }
    public void setCursoId(long cursoId) { this.cursoId = cursoId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Semestre s)) return false;
        return numero == s.numero && ano == s.ano && periodo == s.periodo && cursoId == s.cursoId;
    }

    @Override
    public int hashCode() { return Objects.hash(numero, ano, periodo, cursoId); }

    @Override
    public String toString() {
        return "Semestre{id=" + id + ", numero=" + numero + ", ano=" + ano
                + ", periodo=" + periodo + ", cursoId=" + cursoId + "}";
    }
}
