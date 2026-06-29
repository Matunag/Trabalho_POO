package br.ufg.sgm.dto;

import java.util.List;

/**
 * DTO que representa uma disciplina dentro do relatório de grade curricular.
 */
public class DisciplinaGradeDTO {

    private final String       codigo;
    private final String       nome;
    private final int          chTotal;
    private final boolean      obrigatoria;
    private final List<String> preRequisitos;

    public DisciplinaGradeDTO(String codigo, String nome, int chTotal,
                               boolean obrigatoria, List<String> preRequisitos) {
        this.codigo        = codigo;
        this.nome          = nome;
        this.chTotal       = chTotal;
        this.obrigatoria   = obrigatoria;
        this.preRequisitos = preRequisitos;
    }

    public String       getCodigo()        { return codigo;        }
    public String       getNome()          { return nome;          }
    public int          getChTotal()       { return chTotal;       }
    public boolean      isObrigatoria()    { return obrigatoria;   }
    public List<String> getPreRequisitos() { return preRequisitos; }
}
