package negocio;

import java.sql.Connection;
import java.sql.SQLException;

public interface IConexaoBD {
    Connection conectar() throws SQLException;
    void executarQuery(String sql);
}