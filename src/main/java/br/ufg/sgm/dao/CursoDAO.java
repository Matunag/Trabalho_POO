package br.ufg.sgm.dao;

import br.ufg.sgm.model.academico.Curso;
import br.ufg.sgm.model.enums.ModalidadeEnum;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Curso — implementa {@link GenericDAO} e persiste dados via JDBC/SQLite.
 */
public class CursoDAO implements GenericDAO<Curso, Long> {

    @Override
    public void save(Curso c) throws SQLException {
        String sql = "INSERT INTO curso (id, codigo, nome, carga_horaria_total, modalidade) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, c.getId());
            ps.setString(2, c.getCodigo());
            ps.setString(3, c.getNome());
            ps.setInt(4, c.getCargaHorariaTotal());
            ps.setString(5, c.getModalidade().name());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Curso c) throws SQLException {
        String sql = "UPDATE curso SET codigo=?, nome=?, carga_horaria_total=?, modalidade=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getNome());
            ps.setInt(3, c.getCargaHorariaTotal());
            ps.setString(4, c.getModalidade().name());
            ps.setLong(5, c.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM curso WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Curso> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM curso WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<Curso> findAll() throws SQLException {
        List<Curso> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM curso ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Busca pelo código de negócio único. */
    public Optional<Curso> findByCodigo(String codigo) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM curso WHERE codigo=?")) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    private Curso mapear(ResultSet rs) throws SQLException {
        Curso c = new Curso();
        c.setId(rs.getLong("id"));
        c.setCodigo(rs.getString("codigo"));
        c.setNome(rs.getString("nome"));
        c.setCargaHorariaTotal(rs.getInt("carga_horaria_total"));
        c.setModalidade(ModalidadeEnum.valueOf(rs.getString("modalidade")));
        Curso.atualizarContador(c.getId());
        return c;
    }
}
