package br.ufg.sgm.dto;

/**
 * DTO com o detalhamento de carga horária de um Semestre (RF12, RF13).
 */
public class RelatorioCargaHorariaDTO {

    private final int semestreNumero;
    private final int totalTeorica;
    private final int totalPratica;
    private final int totalDistancia;
    private final int totalGeral;

    public RelatorioCargaHorariaDTO(int semestreNumero,
                                    int totalTeorica, int totalPratica, int totalDistancia) {
        this.semestreNumero  = semestreNumero;
        this.totalTeorica    = totalTeorica;
        this.totalPratica    = totalPratica;
        this.totalDistancia  = totalDistancia;
        this.totalGeral      = totalTeorica + totalPratica + totalDistancia;
    }

    public int getSemestreNumero()  { return semestreNumero;  }
    public int getTotalTeorica()    { return totalTeorica;    }
    public int getTotalPratica()    { return totalPratica;    }
    public int getTotalDistancia()  { return totalDistancia;  }
    public int getTotalGeral()      { return totalGeral;      }
}
