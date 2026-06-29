package br.ufg.sgm.dao;

import br.ufg.sgm.model.academico.Matricula;
import br.ufg.sgm.model.enums.StatusMatriculaEnum;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO de Matrícula.
 * <p>
 * Não implementa {@link GenericDAO} intencionalmente: matrículas não são
 * deletadas fisicamente — apenas canceladas via update de status,
 * preservando o histórico acadêmico do aluno.
 * </p>
 */
public class MatriculaDAO {

    public void save(Matricula m) throws SQLException {
        String sql = "INSERT INTO matricula (id, data_matricula, status, nota_final, frequencia, aluno_id, turma_id) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, m.getId());
            ps.setString(2, m.getDataMatricula().toString());
            ps.setString(3, m.getStatus().name());
            ps.setObject(4, m.getNotaFinal());
            ps.setObject(5, m.getFrequencia());
            ps.setLong(6, m.getAlunoId());
            ps.setLong(7, m.getTurmaId());
            ps.executeUpdate();
        }
    }

    public void update(Matricula m) throws SQLException {
        String sql = "UPDATE matricula SET status=?, nota_final=?, frequencia=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setString(1, m.getStatus().name());
            ps.setObject(2, m.getNotaFinal());
            ps.setObject(3, m.getFrequencia());
            ps.setLong(4, m.getId());
            ps.executeUpdate();
        }
    }

    public Optional<Matricula> findById(long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM matricula WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    public List<Matricula> findAll() throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM matricula")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Matricula> findByAluno(long alunoId) throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM matricula WHERE aluno_id=?")) {
            ps.setLong(1, alunoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Matricula> findByTurma(long turmaId) throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM matricula WHERE turma_id=?")) {
            ps.setLong(1, turmaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Retorna as matrículas concluídas com aprovação de um aluno (para verificação de pré-requisitos). */
    public List<Matricula> findConcluidas(long alunoId) throws SQLException {
        List<Matricula> lista = new ArrayList<>();
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM matricula WHERE aluno_id=? AND status='CONCLUIDA'")) {
            ps.setLong(1, alunoId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Conta as matrículas ativas em uma turma (usado para checar disponibilidade de vagas). */
    public int contarAtivasPorTurma(long turmaId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT COUNT(*) FROM matricula WHERE turma_id=? AND status='ATIVA'")) {
            ps.setLong(1, turmaId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Matricula mapear(ResultSet rs) throws SQLException {
        Matricula m = new Matricula();
        m.setId(rs.getLong("id"));
        m.setDataMatricula(LocalDate.parse(rs.getString("data_matricula")));
        m.setStatus(StatusMatriculaEnum.valueOf(rs.getString("status")));

        double nota = rs.getDouble("nota_final");
        m.setNotaFinal(rs.wasNull() ? null : nota);

        double freq = rs.getDouble("frequencia");
        m.setFrequencia(rs.wasNull() ? null : freq);

        m.setAlunoId(rs.getLong("aluno_id"));
        m.setTurmaId(rs.getLong("turma_id"));
        Matricula.atualizarContador(m.getId());
        return m;
    }
}
