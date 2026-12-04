package funcionarioDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import login.Funcionario;
import sql.Conection;

public class ListarTodos {

    public ArrayList<Funcionario> listarTodos() {
        ArrayList<Funcionario> lista = new ArrayList<>();
        String sql = "SELECT cpf, nome, telefone, email, numero_funcionario, senha FROM funcionarios";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Funcionario(
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("telefone"),
                        rs.getString("email"),
                        rs.getString("numero_funcionario"),
                        rs.getString("senha")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }
}
