package br.ufg.sgm.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utilitário singleton para gerenciar a conexão JDBC com o banco SQLite.
 * O arquivo de banco de dados é criado automaticamente em {@code data/sgm.db}.
 */
public class ConexaoBD {

    private static String URL = "jdbc:sqlite:data/sgm.db";

    private static Connection instancia;

    /** Troca a URL para banco em memória — usar apenas em testes. */
    public static void usarBancoMemoria() {
        URL = "jdbc:sqlite::memory:";
        fechar(); // fecha conexão existente para forçar reabertura com nova URL
    }

    private ConexaoBD() {}

    /**
     * Retorna a conexão ativa, criando-a na primeira chamada.
     *
     * @return conexão JDBC com o banco SQLite
     * @throws SQLException se não for possível abrir a conexão
     */
    public static Connection getConexao() throws SQLException {
        if (instancia == null || instancia.isClosed()) {
            new java.io.File("data").mkdirs(); // cria pasta data/ onde o JAR for executado
            instancia = DriverManager.getConnection(URL);
            instancia.setAutoCommit(true);
        }
        return instancia;
    }

    /**
     * Cria todas as tabelas do SGM se ainda não existirem.
     * Deve ser chamado uma única vez na inicialização da aplicação.
     *
     * @throws SQLException se ocorrer erro de DDL
     */
    public static void inicializarBanco() throws SQLException {
        try (Statement stmt = getConexao().createStatement()) {

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS curso (
                    id                 INTEGER PRIMARY KEY,
                    codigo             TEXT    NOT NULL UNIQUE,
                    nome               TEXT    NOT NULL,
                    carga_horaria_total INTEGER NOT NULL,
                    modalidade         TEXT    NOT NULL
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS semestre (
                    id       INTEGER PRIMARY KEY,
                    numero   INTEGER NOT NULL,
                    ano      INTEGER NOT NULL,
                    periodo  TEXT    NOT NULL,
                    curso_id INTEGER NOT NULL,
                    FOREIGN KEY (curso_id) REFERENCES curso(id)
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS disciplina (
                    id           INTEGER PRIMARY KEY,
                    codigo       TEXT    NOT NULL UNIQUE,
                    nome         TEXT    NOT NULL,
                    ch_teorica   INTEGER NOT NULL DEFAULT 0,
                    ch_pratica   INTEGER NOT NULL DEFAULT 0,
                    ch_distancia INTEGER NOT NULL DEFAULT 0
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS disciplina_prereq (
                    disciplina_id  INTEGER NOT NULL,
                    prereq_id      INTEGER NOT NULL,
                    PRIMARY KEY (disciplina_id, prereq_id),
                    FOREIGN KEY (disciplina_id) REFERENCES disciplina(id),
                    FOREIGN KEY (prereq_id)     REFERENCES disciplina(id)
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS grade_curricular (
                    id            INTEGER PRIMARY KEY,
                    semestre_id   INTEGER NOT NULL,
                    disciplina_id INTEGER NOT NULL,
                    obrigatoria   INTEGER NOT NULL DEFAULT 1,
                    UNIQUE (semestre_id, disciplina_id),
                    FOREIGN KEY (semestre_id)   REFERENCES semestre(id),
                    FOREIGN KEY (disciplina_id) REFERENCES disciplina(id)
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS coordenador (
                    id          INTEGER PRIMARY KEY,
                    nome        TEXT    NOT NULL,
                    cpf         TEXT    NOT NULL UNIQUE,
                    email       TEXT,
                    matricula   TEXT    NOT NULL UNIQUE,
                    departamento TEXT
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS professor (
                    id           INTEGER PRIMARY KEY,
                    nome         TEXT    NOT NULL,
                    cpf          TEXT    NOT NULL UNIQUE,
                    email        TEXT,
                    matricula    TEXT    NOT NULL UNIQUE,
                    titulacao    TEXT    NOT NULL,
                    departamento TEXT
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS aluno (
                    id            INTEGER PRIMARY KEY,
                    nome          TEXT    NOT NULL,
                    cpf           TEXT    NOT NULL UNIQUE,
                    email         TEXT,
                    matricula     TEXT    NOT NULL UNIQUE,
                    periodo_atual INTEGER NOT NULL DEFAULT 1,
                    curso_id      INTEGER NOT NULL,
                    FOREIGN KEY (curso_id) REFERENCES curso(id)
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS turma (
                    id            INTEGER PRIMARY KEY,
                    codigo        TEXT    NOT NULL UNIQUE,
                    vagas         INTEGER NOT NULL,
                    horario       TEXT,
                    sala          TEXT,
                    status        TEXT    NOT NULL DEFAULT 'ABERTA',
                    disciplina_id INTEGER NOT NULL,
                    semestre_id   INTEGER NOT NULL,
                    professor_id  INTEGER NOT NULL,
                    FOREIGN KEY (disciplina_id) REFERENCES disciplina(id),
                    FOREIGN KEY (semestre_id)   REFERENCES semestre(id),
                    FOREIGN KEY (professor_id)  REFERENCES professor(id)
                )""");

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS matricula (
                    id             INTEGER PRIMARY KEY,
                    data_matricula TEXT    NOT NULL,
                    status         TEXT    NOT NULL DEFAULT 'ATIVA',
                    nota_final     REAL,
                    frequencia     REAL,
                    aluno_id       INTEGER NOT NULL,
                    turma_id       INTEGER NOT NULL,
                    FOREIGN KEY (aluno_id) REFERENCES aluno(id),
                    FOREIGN KEY (turma_id) REFERENCES turma(id)
                )""");
        }
    }

    /** Fecha a conexão com o banco. */
    public static void fechar() {
        try {
            if (instancia != null && !instancia.isClosed()) instancia.close();
        } catch (SQLException ignored) {}
    }
}
