package br.ufg.sgm.dao;

import br.ufg.sgm.model.pessoa.Aluno;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO de Aluno. */
public class AlunoDAO implements GenericDAO<Aluno, Long> {

    @Override
    public void save(Aluno a) throws SQLException {
        String sql = "INSERT INTO aluno (id, nome, cpf, email, matricula, periodo_atual, curso_id) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, a.getId());
            ps.setString(2, a.getNome());
            ps.setString(3, a.getCpf());
            ps.setString(4, a.getEmail());
            ps.setString(5, a.getMatricula());
            ps.setInt(6, a.getPeriodoAtual());
            ps.setLong(7, a.getCursoId());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Aluno a) throws SQLException {
        String sql = "UPDATE aluno SET nome=?, cpf=?, email=?, matricula=?, periodo_atual=?, curso_id=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setString(1, a.getNome());
            ps.setString(2, a.getCpf());
            ps.setString(3, a.getEmail());
            ps.setString(4, a.getMatricula());
            ps.setInt(5, a.getPeriodoAtual());
            ps.setLong(6, a.getCursoId());
            ps.setLong(7, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM aluno WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Aluno> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM aluno WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<Aluno> findAll() throws SQLException {
        List<Aluno> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM aluno ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Busca pelo número de matrícula acadêmica. */
    public Optional<Aluno> findByMatricula(String matricula) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM aluno WHERE matricula=?")) {
            ps.setString(1, matricula);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    /** Retorna todos os alunos matriculados em um curso. */
    public List<Aluno> findByCurso(long cursoId) throws SQLException {
        List<Aluno> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM aluno WHERE curso_id=? ORDER BY nome")) {
            ps.setLong(1, cursoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Aluno mapear(ResultSet rs) throws SQLException {
        Aluno a = new Aluno();
        a.setId(rs.getLong("id"));
        a.setNome(rs.getString("nome"));
        a.setCpf(rs.getString("cpf"));
        a.setEmail(rs.getString("email"));
        a.setMatricula(rs.getString("matricula"));
        a.setPeriodoAtual(rs.getInt("periodo_atual"));
        a.setCursoId(rs.getLong("curso_id"));
        Aluno.atualizarContador(a.getId());
        return a;
    }
}
