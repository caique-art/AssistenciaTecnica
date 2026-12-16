package funcionarioDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import login.Funcionario;
import sql.Conection;

public class Inserir {

    public void inserir(Funcionario funcionario) {
        String sql = "INSERT INTO funcionarios (cpf, nome, telefone, email, numero_funcionario, senha) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, funcionario.getCpf());
            stmt.setString(2, funcionario.getNome());
            stmt.setString(3, funcionario.getTelefone());
            stmt.setString(4, funcionario.getEmail());
            stmt.setInt(5, Integer.parseInt(funcionario.getNumeroFuncionario()));
            stmt.setString(6, funcionario.getSenha());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar funcionário: " + e.getMessage(), e);
        }
    }
}
