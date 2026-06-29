package br.ufg.sgm.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Interface genérica de persistência (item I – Interface).
 * Define o contrato CRUD básico aplicado a todas as entidades do SGM.
 *
 * @param <T>  tipo da entidade
 * @param <ID> tipo do identificador (normalmente {@code Long})
 */
public interface GenericDAO<T, ID> {

    /**
     * Persiste uma nova entidade no banco.
     *
     * @param entidade entidade a ser salva
     * @throws SQLException se ocorrer erro de persistência
     */
    void save(T entidade) throws SQLException;

    /**
     * Atualiza os dados de uma entidade existente.
     *
     * @param entidade entidade com dados atualizados
     * @throws SQLException se ocorrer erro de persistência
     */
    void update(T entidade) throws SQLException;

    /**
     * Remove uma entidade pelo seu identificador.
     *
     * @param id identificador da entidade a remover
     * @throws SQLException se ocorrer erro de persistência
     */
    void delete(ID id) throws SQLException;

    /**
     * Busca uma entidade pelo seu identificador.
     *
     * @param id identificador
     * @return {@link Optional} com a entidade, ou vazio se não encontrada
     * @throws SQLException se ocorrer erro de consulta
     */
    Optional<T> findById(ID id) throws SQLException;

    /**
     * Retorna todas as entidades persistidas.
     *
     * @return lista (possivelmente vazia) de entidades
     * @throws SQLException se ocorrer erro de consulta
     */
    List<T> findAll() throws SQLException;
}
