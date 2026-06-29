package br.ufg.sgm.dao;

import br.ufg.sgm.model.enums.TitulacaoEnum;
import br.ufg.sgm.model.pessoa.Professor;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO de Professor. */
public class ProfessorDAO implements GenericDAO<Professor, Long> {

    @Override
    public void save(Professor p) throws SQLException {
        String sql = "INSERT INTO professor (id, nome, cpf, email, matricula, titulacao, departamento) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, p.getId());
            ps.setString(2, p.getNome());
            ps.setString(3, p.getCpf());
            ps.setString(4, p.getEmail());
            ps.setString(5, p.getMatricula());
            ps.setString(6, p.getTitulacao().name());
            ps.setString(7, p.getDepartamento());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Professor p) throws SQLException {
        String sql = "UPDATE professor SET nome=?, cpf=?, email=?, matricula=?, titulacao=?, departamento=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getCpf());
            ps.setString(3, p.getEmail());
            ps.setString(4, p.getMatricula());
            ps.setString(5, p.getTitulacao().name());
            ps.setString(6, p.getDepartamento());
            ps.setLong(7, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM professor WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Professor> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM professor WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<Professor> findAll() throws SQLException {
        List<Professor> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM professor ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Busca pelo número de matrícula funcional. */
    public Optional<Professor> findByMatricula(String matricula) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM professor WHERE matricula=?")) {
            ps.setString(1, matricula);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    private Professor mapear(ResultSet rs) throws SQLException {
        Professor p = new Professor();
        p.setId(rs.getLong("id"));
        p.setNome(rs.getString("nome"));
        p.setCpf(rs.getString("cpf"));
        p.setEmail(rs.getString("email"));
        p.setMatricula(rs.getString("matricula"));
        p.setTitulacao(TitulacaoEnum.valueOf(rs.getString("titulacao")));
        p.setDepartamento(rs.getString("departamento"));
        Professor.atualizarContador(p.getId());
        return p;
    }
}
