package funcionarioDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import login.Funcionario;
import sql.Conection;
import util.Validacao;

public class BuscarPorNumero {

    // Usado no login: o funcionário entra pelo seu número de funcionário
    public Funcionario buscarPorNumero(String numero) {
        if (!Validacao.numeroFuncionarioValido(numero)) {
            return null;
        }
        int numeroInt;
        try {
            numeroInt = Integer.parseInt(numero);
        } catch (NumberFormatException e) {
            return null;
        }

        String sql = "SELECT cpf, nome, telefone, email, numero_funcionario, senha FROM funcionarios WHERE numero_funcionario = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, numeroInt);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Funcionario(
                            rs.getString("nome"),
                            rs.getString("cpf"),
                            rs.getString("telefone"),
                            rs.getString("email"),
                            rs.getString("numero_funcionario"),
                            rs.getString("senha")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar funcionário: " + e.getMessage(), e);
        }
        return null;
    }
}
