package br.ufg.sgm.model.pessoa;

import br.ufg.sgm.model.enums.TitulacaoEnum;

/**
 * Docente responsável por ministrar turmas.
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Professor extends Pessoa {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private String        matricula;
    private TitulacaoEnum titulacao;
    private String        departamento;

    public Professor() {}

    /**
     * Cria um Professor com ID gerado automaticamente.
     *
     * @param nome        nome completo
     * @param cpf         CPF único
     * @param email       e-mail de contato
     * @param matricula   matrícula funcional única
     * @param titulacao   nível de titulação
     * @param departamento departamento de lotação
     */
    public Professor(String nome, String cpf, String email,
                     String matricula, TitulacaoEnum titulacao, String departamento) {
        super(proximoId++, nome, cpf, email);
        this.matricula    = matricula;
        this.titulacao    = titulacao;
        this.departamento = departamento;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    public String getMatricula()                   { return matricula; }
    public void setMatricula(String matricula)     { this.matricula = matricula; }

    public TitulacaoEnum getTitulacao()               { return titulacao; }
    public void setTitulacao(TitulacaoEnum titulacao) { this.titulacao = titulacao; }

    public String getDepartamento()                    { return departamento; }
    public void setDepartamento(String departamento)   { this.departamento = departamento; }
}
