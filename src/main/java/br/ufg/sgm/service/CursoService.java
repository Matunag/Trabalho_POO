package br.ufg.sgm.service;

import br.ufg.sgm.dao.AlunoDAO;
import br.ufg.sgm.dao.CursoDAO;
import br.ufg.sgm.dao.SemestreDAO;
import br.ufg.sgm.exception.*;
import br.ufg.sgm.model.academico.Curso;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Serviço de Curso — implementa RF01.
 * Garante integridade referencial antes de excluir (RNF05).
 */
public class CursoService {

    private final CursoDAO    cursoDAO    = new CursoDAO();
    private final SemestreDAO semestreDAO = new SemestreDAO();
    private final AlunoDAO    alunoDAO    = new AlunoDAO();

    /**
     * Cadastra um novo Curso, validando código único e carga horária positiva.
     *
     * @param curso curso a cadastrar
     * @throws DadoInvalidoException         se os dados forem inválidos
     * @throws ViolacaoIntegridadeException  se o código já existir
     * @throws SgmException                  em caso de erro de persistência
     */
    public void cadastrarCurso(Curso curso) {
        validar(curso);
        try {
            if (cursoDAO.findByCodigo(curso.getCodigo()).isPresent())
                throw new ViolacaoIntegridadeException("Já existe um curso com o código '" + curso.getCodigo() + "'.");
            cursoDAO.save(curso);
        } catch (SQLException e) {
            throw new SgmException("Erro ao cadastrar curso.", e);
        }
    }

    /**
     * Atualiza os dados de um Curso existente.
     *
     * @param curso curso com dados atualizados (deve conter id válido)
     */
    public void editarCurso(Curso curso) {
        validar(curso);
        try {
            buscarPorId(curso.getId());
            cursoDAO.update(curso);
        } catch (SQLException e) {
            throw new SgmException("Erro ao editar curso.", e);
        }
    }

    /**
     * Remove um Curso, bloqueando se houver semestres ou alunos vinculados.
     *
     * @param cursoId ID do curso a remover
     * @throws ViolacaoIntegridadeException se houver dependências
     */
    public void excluirCurso(long cursoId) {
        try {
            buscarPorId(cursoId);
            if (!semestreDAO.findByCurso(cursoId).isEmpty())
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: o curso possui semestres vinculados.");
            if (!alunoDAO.findByCurso(cursoId).isEmpty())
                throw new ViolacaoIntegridadeException(
                        "Não é possível excluir: o curso possui alunos vinculados.");
            cursoDAO.delete(cursoId);
        } catch (SQLException e) {
            throw new SgmException("Erro ao excluir curso.", e);
        }
    }

    /**
     * Retorna todos os cursos cadastrados.
     *
     * @return lista de cursos (pode ser vazia)
     */
    public List<Curso> listarCursos() {
        try {
            return cursoDAO.findAll();
        } catch (SQLException e) {
            throw new SgmException("Erro ao listar cursos.", e);
        }
    }

    /**
     * Busca um Curso pelo ID.
     *
     * @param cursoId ID do curso
     * @return o curso encontrado
     * @throws EntidadeNaoEncontradaException se não existir
     */
    public Curso buscarPorId(long cursoId) {
        try {
            return cursoDAO.findById(cursoId)
                    .orElseThrow(() -> new EntidadeNaoEncontradaException("Curso", cursoId));
        } catch (SQLException e) {
            throw new SgmException("Erro ao buscar curso.", e);
        }
    }

    private void validar(Curso c) {
        List<String> erros = new ArrayList<>();
        if (c.getCodigo() == null || c.getCodigo().isBlank())  erros.add("Código é obrigatório.");
        if (c.getNome() == null || c.getNome().isBlank())      erros.add("Nome é obrigatório.");
        if (c.getCargaHorariaTotal() <= 0)                     erros.add("Carga horária total deve ser positiva.");
        if (c.getModalidade() == null)                         erros.add("Modalidade é obrigatória.");
        if (!erros.isEmpty()) throw new DadoInvalidoException(String.join(" | ", erros));
    }
}
