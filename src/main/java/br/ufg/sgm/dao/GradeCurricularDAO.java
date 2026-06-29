package br.ufg.sgm.dao;

import br.ufg.sgm.model.academico.GradeCurricular;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO de GradeCurricular. */
public class GradeCurricularDAO implements GenericDAO<GradeCurricular, Long> {

    @Override
    public void save(GradeCurricular g) throws SQLException {
        String sql = "INSERT INTO grade_curricular (id, semestre_id, disciplina_id, obrigatoria) VALUES (?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, g.getId());
            ps.setLong(2, g.getSemestreId());
            ps.setLong(3, g.getDisciplinaId());
            ps.setInt(4, g.isObrigatoria() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    @Override
    public void update(GradeCurricular g) throws SQLException {
        String sql = "UPDATE grade_curricular SET obrigatoria=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setInt(1, g.isObrigatoria() ? 1 : 0);
            ps.setLong(2, g.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM grade_curricular WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<GradeCurricular> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM grade_curricular WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<GradeCurricular> findAll() throws SQLException {
        List<GradeCurricular> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM grade_curricular")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Remove todas as entradas de grade de um semestre (cascade ao excluir semestre). */
    public void deleteAllBySemestre(long semestreId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM grade_curricular WHERE semestre_id=?")) {
            ps.setLong(1, semestreId);
            ps.executeUpdate();
        }
    }

    /** Retorna true se a disciplina está vinculada em alguma grade. */
    public boolean existePorDisciplina(long disciplinaId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT COUNT(*) FROM grade_curricular WHERE disciplina_id=?")) {
            ps.setLong(1, disciplinaId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Retorna todas as entradas de grade de um semestre. */
    public List<GradeCurricular> findBySemestre(long semestreId) throws SQLException {
        List<GradeCurricular> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM grade_curricular WHERE semestre_id=?")) {
            ps.setLong(1, semestreId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Retorna todas as entradas de grade de um curso, navegando via semestre.
     * Usa JOIN para filtrar pelo curso_id da tabela semestre.
     */
    public List<GradeCurricular> findByCurso(long cursoId) throws SQLException {
        List<GradeCurricular> lista = new ArrayList<>();
        String sql = """
            SELECT g.* FROM grade_curricular g
            JOIN semestre s ON s.id = g.semestre_id
            WHERE s.curso_id = ?
            ORDER BY s.numero, g.disciplina_id""";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, cursoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private GradeCurricular mapear(ResultSet rs) throws SQLException {
        GradeCurricular g = new GradeCurricular();
        g.setId(rs.getLong("id"));
        g.setSemestreId(rs.getLong("semestre_id"));
        g.setDisciplinaId(rs.getLong("disciplina_id"));
        g.setObrigatoria(rs.getInt("obrigatoria") == 1);
        GradeCurricular.atualizarContador(g.getId());
        return g;
    }
}
