package clienteDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import login.Clientes;
import sql.Conection;

public class Inserir {

    public void inserir(Clientes cliente) {
        String sql = "INSERT INTO clientes (cpf, nome, telefone, email, senha) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cliente.getCpf());
            stmt.setString(2, cliente.getNome());
            stmt.setString(3, cliente.getTelefone());
            stmt.setString(4, cliente.getEmail());
            stmt.setString(5, cliente.getSenha());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar cliente: " + e.getMessage(), e);
        }
    }
}
