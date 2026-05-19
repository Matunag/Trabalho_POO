package br.ufg.sgm.model.academico;

import br.ufg.sgm.model.enums.ModalidadeEnum;
import java.util.Objects;


public class Curso {

    private Long id;
    private String codigo;
    private String nome;
    private int cargaHorariaTotal;
    private ModalidadeEnum modalidade;


    public Curso() {}

    public Curso(String codigo, String nome, int cargaHorariaTotal, ModalidadeEnum modalidade) {
        this.codigo            = codigo;
        this.nome              = nome;
        this.cargaHorariaTotal = cargaHorariaTotal;
        this.modalidade        = modalidade;
    }


    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public int getCargaHorariaTotal() { return cargaHorariaTotal; }
    public void setCargaHorariaTotal(int cargaHorariaTotal) { this.cargaHorariaTotal = cargaHorariaTotal; }

    public ModalidadeEnum getModalidade() { return modalidade; }
    public void setModalidade(ModalidadeEnum modalidade) { this.modalidade = modalidade; }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Curso)) return false;
        Curso curso = (Curso) o;
        return Objects.equals(codigo, curso.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return "Curso{id=" + id + ", codigo='" + codigo + "', nome='" + nome + "'}";
    }
}
