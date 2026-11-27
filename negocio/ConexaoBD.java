package negocio;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBD implements IConexaoBD {
    private static final String URL = "jdbc:sqlite:techlab.db";

    @Override
    public Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    @Override
    public void executarQuery(String sql) {
        try (Connection conn = conectar();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Erro ao executar query SQL: " + e.getMessage(), e);
        }
    }

    public void inicializarBanco() {
        String sqlAtivos = """
            CREATE TABLE IF NOT EXISTS ativos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                patrimonio TEXT NOT NULL UNIQUE,
                modelo TEXT NOT NULL,
                status TEXT NOT NULL,
                categoria TEXT NOT NULL,
                detalhe_especifico TEXT
            );
            """;

        String sqlChamados = """
            CREATE TABLE IF NOT EXISTS chamados (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                titulo TEXT NOT NULL,
                descricao TEXT NOT NULL,
                prioridade TEXT NOT NULL,
                aberto INTEGER NOT NULL,
                ativo_id INTEGER NOT NULL,
                FOREIGN KEY (ativo_id) REFERENCES ativos(id)
            );
            """;

        executarQuery(sqlAtivos);
        executarQuery(sqlChamados);
    }
}