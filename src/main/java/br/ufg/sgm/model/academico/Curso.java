package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.ModalidadeEnum;
import java.util.Objects;

/**
 * Entidade raiz da estrutura curricular.
 * Um Curso é composto por um ou mais Semestres (composição).
 * <p>
 * {@code cargaHorariaTotal} representa o valor regulatório (ex.: carga mínima
 * exigida pelo MEC), não calculado a partir das disciplinas.
 * </p>
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Curso {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private long          id;
    private String        codigo;
    private String        nome;
    private int           cargaHorariaTotal;
    private ModalidadeEnum modalidade;

    public Curso() {}

    /**
     * Cria um Curso com ID gerado automaticamente.
     *
     * @param codigo            código único do curso
     * @param nome              nome completo
     * @param cargaHorariaTotal carga horária total regulatória
     * @param modalidade        modalidade de oferta
     */
    public Curso(String codigo, String nome, int cargaHorariaTotal, ModalidadeEnum modalidade) {
        this.id                = proximoId++;
        this.codigo            = codigo;
        this.nome              = nome;
        this.cargaHorariaTotal = cargaHorariaTotal;
        this.modalidade        = modalidade;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    public long getId()                            { return id; }
    public void setId(long id)                     { this.id = id; }

    public String getCodigo()                      { return codigo; }
    public void setCodigo(String codigo)           { this.codigo = codigo; }

    public String getNome()                        { return nome; }
    public void setNome(String nome)               { this.nome = nome; }

    public int getCargaHorariaTotal()                          { return cargaHorariaTotal; }
    public void setCargaHorariaTotal(int cargaHorariaTotal)    { this.cargaHorariaTotal = cargaHorariaTotal; }

    public ModalidadeEnum getModalidade()                      { return modalidade; }
    public void setModalidade(ModalidadeEnum modalidade)       { this.modalidade = modalidade; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Curso)) return false;
        return Objects.equals(codigo, ((Curso) o).codigo);
    }

    @Override
    public int hashCode() { return Objects.hash(codigo); }

    @Override
    public String toString() {
        return "Curso{id=" + id + ", codigo='" + codigo + "', nome='" + nome + "'}";
    }
}
