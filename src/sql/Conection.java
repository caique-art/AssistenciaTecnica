package sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conection {

    private static final String URL = "jdbc:mysql://localhost:3306/assistencia_tecnica";
    private static final String USER = "root";
    private static final String PASS = "alunolab"; // Troque pela senha real do seu MySQL

    // Classe utilitária: todos os métodos são estáticos, não precisa ser instanciada
    private Conection() {
    }

    // Usado pelas classes DAO para abrir conexão na hora de executar cada SQL
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Testa se o banco está acessível e respondendo
    public static boolean testarConexao() {
        try (Connection con = getConnection()) {
            return con.isValid(5);
        } catch (SQLException e) {
            return false;
        }
    }
}
