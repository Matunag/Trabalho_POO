package br.ufg.sgm.dao;

import br.ufg.sgm.model.academico.Turma;
import br.ufg.sgm.model.enums.StatusTurmaEnum;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO de Turma. */
public class TurmaDAO implements GenericDAO<Turma, Long> {

    @Override
    public void save(Turma t) throws SQLException {
        String sql = "INSERT INTO turma (id, codigo, vagas, horario, sala, status, disciplina_id, semestre_id, professor_id) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, t.getId());
            ps.setString(2, t.getCodigo());
            ps.setInt(3, t.getVagas());
            ps.setString(4, t.getHorario());
            ps.setString(5, t.getSala());
            ps.setString(6, t.getStatus().name());
            ps.setLong(7, t.getDisciplinaId());
            ps.setLong(8, t.getSemestreId());
            ps.setLong(9, t.getProfessorId());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Turma t) throws SQLException {
        String sql = "UPDATE turma SET codigo=?, vagas=?, horario=?, sala=?, status=?, disciplina_id=?, semestre_id=?, professor_id=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setString(1, t.getCodigo());
            ps.setInt(2, t.getVagas());
            ps.setString(3, t.getHorario());
            ps.setString(4, t.getSala());
            ps.setString(5, t.getStatus().name());
            ps.setLong(6, t.getDisciplinaId());
            ps.setLong(7, t.getSemestreId());
            ps.setLong(8, t.getProfessorId());
            ps.setLong(9, t.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM turma WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Turma> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM turma WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<Turma> findAll() throws SQLException {
        List<Turma> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM turma ORDER BY codigo")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Optional<Turma> findByCodigo(String codigo) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM turma WHERE codigo=?")) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    public List<Turma> findByProfessor(long professorId) throws SQLException {
        List<Turma> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM turma WHERE professor_id=? ORDER BY codigo")) {
            ps.setLong(1, professorId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Turma> findBySemestre(long semestreId) throws SQLException {
        List<Turma> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM turma WHERE semestre_id=? ORDER BY codigo")) {
            ps.setLong(1, semestreId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Retorna true se existe turma vinculada a esta disciplina. */
    public boolean existePorDisciplina(long disciplinaId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT COUNT(*) FROM turma WHERE disciplina_id=?")) {
            ps.setLong(1, disciplinaId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    public List<Turma> findByStatus(StatusTurmaEnum status) throws SQLException {
        List<Turma> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM turma WHERE status=? ORDER BY codigo")) {
            ps.setString(1, status.name());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Turma mapear(ResultSet rs) throws SQLException {
        Turma t = new Turma();
        t.setId(rs.getLong("id"));
        t.setCodigo(rs.getString("codigo"));
        t.setVagas(rs.getInt("vagas"));
        t.setHorario(rs.getString("horario"));
        t.setSala(rs.getString("sala"));
        t.setStatus(StatusTurmaEnum.valueOf(rs.getString("status")));
        t.setDisciplinaId(rs.getLong("disciplina_id"));
        t.setSemestreId(rs.getLong("semestre_id"));
        t.setProfessorId(rs.getLong("professor_id"));
        Turma.atualizarContador(t.getId());
        return t;
    }
}
