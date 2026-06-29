package br.ufg.sgm.dao;

import br.ufg.sgm.model.academico.Semestre;
import br.ufg.sgm.model.enums.PeriodoEnum;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO de Semestre. */
public class SemestreDAO implements GenericDAO<Semestre, Long> {

    @Override
    public void save(Semestre s) throws SQLException {
        String sql = "INSERT INTO semestre (id, numero, ano, periodo, curso_id) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, s.getId());
            ps.setInt(2, s.getNumero());
            ps.setInt(3, s.getAno());
            ps.setString(4, s.getPeriodo().name());
            ps.setLong(5, s.getCursoId());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Semestre s) throws SQLException {
        String sql = "UPDATE semestre SET numero=?, ano=?, periodo=?, curso_id=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setInt(1, s.getNumero());
            ps.setInt(2, s.getAno());
            ps.setString(3, s.getPeriodo().name());
            ps.setLong(4, s.getCursoId());
            ps.setLong(5, s.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM semestre WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Semestre> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM semestre WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<Semestre> findAll() throws SQLException {
        List<Semestre> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM semestre ORDER BY ano, numero")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Retorna todos os semestres de um curso. */
    public List<Semestre> findByCurso(long cursoId) throws SQLException {
        List<Semestre> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM semestre WHERE curso_id=? ORDER BY numero")) {
            ps.setLong(1, cursoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Semestre mapear(ResultSet rs) throws SQLException {
        Semestre s = new Semestre();
        s.setId(rs.getLong("id"));
        s.setNumero(rs.getInt("numero"));
        s.setAno(rs.getInt("ano"));
        s.setPeriodo(PeriodoEnum.valueOf(rs.getString("periodo")));
        s.setCursoId(rs.getLong("curso_id"));
        Semestre.atualizarContador(s.getId());
        return s;
    }
}
