package br.ufg.sgm.model.pessoa;

/**
 * Gestor acadêmico com acesso completo a todas as funcionalidades do SGM.
 * ID gerado automaticamente pelo atributo estático {@code proximoId} (item G).
 */
public class Coordenador extends Pessoa {

    /** Contador estático para geração automática de IDs sequenciais. */
    private static long proximoId = 1;

    private String matricula;
    private String departamento;

    public Coordenador() {}

    /**
     * Cria um Coordenador com ID gerado automaticamente.
     *
     * @param nome        nome completo
     * @param cpf         CPF único
     * @param email       e-mail de contato
     * @param matricula   matrícula funcional única
     * @param departamento departamento ao qual está vinculado
     */
    public Coordenador(String nome, String cpf, String email,
                       String matricula, String departamento) {
        super(proximoId++, nome, cpf, email);
        this.matricula    = matricula;
        this.departamento = departamento;
    }

    /** Atualiza o contador para IDs carregados do banco. */
    public static void atualizarContador(long idCarregado) {
        if (idCarregado >= proximoId) proximoId = idCarregado + 1;
    }

    public String getMatricula()                   { return matricula; }
    public void setMatricula(String matricula)     { this.matricula = matricula; }

    public String getDepartamento()                    { return departamento; }
    public void setDepartamento(String departamento)   { this.departamento = departamento; }
}
