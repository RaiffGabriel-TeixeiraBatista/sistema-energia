package energia.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Fabrica de conexoes com o PostgreSQL (le db.properties do classpath). */
public class Conexao {

    private static final Properties PROPS = carregar();

    private Conexao() {
    }

    private static Properties carregar() {
        Properties p = new Properties();
        try (InputStream in = Conexao.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Arquivo db.properties nao encontrado em src/main/resources.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler db.properties: " + e.getMessage(), e);
        }
        return p;
    }

    public static Connection getConexao() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("db.url"),
                PROPS.getProperty("db.user"),
                PROPS.getProperty("db.password"));
    }
}
