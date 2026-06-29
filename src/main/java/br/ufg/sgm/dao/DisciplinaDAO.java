package br.ufg.sgm.dao;

import br.ufg.sgm.model.academico.Disciplina;
import br.ufg.sgm.util.ConexaoBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** DAO de Disciplina, incluindo gestão de pré-requisitos. */
public class DisciplinaDAO implements GenericDAO<Disciplina, Long> {

    @Override
    public void save(Disciplina d) throws SQLException {
        String sql = "INSERT INTO disciplina (id, codigo, nome, ch_teorica, ch_pratica, ch_distancia) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, d.getId());
            ps.setString(2, d.getCodigo());
            ps.setString(3, d.getNome());
            ps.setInt(4, d.getChTeorica());
            ps.setInt(5, d.getChPratica());
            ps.setInt(6, d.getChDistancia());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Disciplina d) throws SQLException {
        String sql = "UPDATE disciplina SET codigo=?, nome=?, ch_teorica=?, ch_pratica=?, ch_distancia=? WHERE id=?";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setString(1, d.getCodigo());
            ps.setString(2, d.getNome());
            ps.setInt(3, d.getChTeorica());
            ps.setInt(4, d.getChPratica());
            ps.setInt(5, d.getChDistancia());
            ps.setLong(6, d.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM disciplina WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public Optional<Disciplina> findById(Long id) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM disciplina WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    @Override
    public List<Disciplina> findAll() throws SQLException {
        List<Disciplina> lista = new ArrayList<>();
        try (Statement st = ConexaoBD.getConexao().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM disciplina ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /** Busca pelo código de negócio único. */
    public Optional<Disciplina> findByCodigo(String codigo) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT * FROM disciplina WHERE codigo=?")) {
            ps.setString(1, codigo);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
        }
    }

    /** Vincula uma disciplina como pré-requisito de outra. */
    public void addPreRequisito(long disciplinaId, long preRequisitoId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "INSERT OR IGNORE INTO disciplina_prereq (disciplina_id, prereq_id) VALUES (?,?)")) {
            ps.setLong(1, disciplinaId);
            ps.setLong(2, preRequisitoId);
            ps.executeUpdate();
        }
    }

    /** Remove uma relação de pré-requisito. */
    public void removePreRequisito(long disciplinaId, long preRequisitoId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "DELETE FROM disciplina_prereq WHERE disciplina_id=? AND prereq_id=?")) {
            ps.setLong(1, disciplinaId);
            ps.setLong(2, preRequisitoId);
            ps.executeUpdate();
        }
    }

    /** Retorna true se a disciplina aparece como pré-requisito de alguma outra. */
    public boolean isPrerequisitoDe(long disciplinaId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT COUNT(*) FROM disciplina_prereq WHERE prereq_id=?")) {
            ps.setLong(1, disciplinaId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** Retorna true se a disciplina possui pré-requisitos definidos. */
    public boolean temPreRequisitos(long disciplinaId) throws SQLException {
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                "SELECT COUNT(*) FROM disciplina_prereq WHERE disciplina_id=?")) {
            ps.setLong(1, disciplinaId);
            ResultSet rs = ps.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /**
     * BFS no grafo de pré-requisitos: retorna true se 'destino' é alcançável a
     * partir de 'origem' seguindo as arestas "disciplina exige prereq".
     * Usado para detectar ciclos antes de adicionar um novo pré-requisito.
     */
    public boolean existeCaminhoPreRequisito(long origem, long destino) throws SQLException {
        java.util.Set<Long>   visitados = new java.util.HashSet<>();
        java.util.Queue<Long> fila      = new java.util.LinkedList<>();
        fila.add(origem);
        while (!fila.isEmpty()) {
            long atual = fila.poll();
            if (atual == destino) return true;
            if (!visitados.add(atual)) continue;
            try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(
                    "SELECT prereq_id FROM disciplina_prereq WHERE disciplina_id=?")) {
                ps.setLong(1, atual);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) fila.add(rs.getLong(1));
            }
        }
        return false;
    }

    /** Retorna a lista de pré-requisitos de uma disciplina. */
    public List<Disciplina> findPreRequisitos(long disciplinaId) throws SQLException {
        List<Disciplina> lista = new ArrayList<>();
        String sql = """
            SELECT d.* FROM disciplina d
            JOIN disciplina_prereq p ON p.prereq_id = d.id
            WHERE p.disciplina_id = ?
            ORDER BY d.nome""";
        try (PreparedStatement ps = ConexaoBD.getConexao().prepareStatement(sql)) {
            ps.setLong(1, disciplinaId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    private Disciplina mapear(ResultSet rs) throws SQLException {
        Disciplina d = new Disciplina();
        d.setId(rs.getLong("id"));
        d.setCodigo(rs.getString("codigo"));
        d.setNome(rs.getString("nome"));
        d.setChTeorica(rs.getInt("ch_teorica"));
        d.setChPratica(rs.getInt("ch_pratica"));
        d.setChDistancia(rs.getInt("ch_distancia"));
        Disciplina.atualizarContador(d.getId());
        return d;
    }
}
