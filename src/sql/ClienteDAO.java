package sql;

import java.sql.*;
import java.util.ArrayList;
import login.Clientes;

public class ClienteDAO {

    // CADASTRAR (substitui o listaClientes.add(...))
    public void inserir(Clientes cliente) {
        String sql = "INSERT INTO clientes (cpf, nome, telefone, email) VALUES (?, ?, ?, ?)";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cliente.getCpf());
            stmt.setString(2, cliente.getNome());
            stmt.setString(3, cliente.getTelefone());
            stmt.setString(4, cliente.getEmail());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar cliente: " + e.getMessage(), e);
        }
    }

    // BUSCAR (substitui o for que percorria listaClientes)
    public Clientes buscarPorCpf(String cpf) {
        String sql = "SELECT cpf, nome, telefone, email FROM clientes WHERE cpf = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Clientes(
                            rs.getString("nome"),
                            rs.getString("cpf"),
                            rs.getString("telefone"),
                            rs.getString("email")
                    );
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar cliente: " + e.getMessage(), e);
        }
        return null;
    }

    // LISTAR (aqui o ArrayList continua sendo usado!)
    public ArrayList<Clientes> listarTodos() {
        ArrayList<Clientes> lista = new ArrayList<>();
        String sql = "SELECT cpf, nome, telefone, email FROM clientes";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(new Clientes(
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("telefone"),
                        rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    // EXCLUIR (substitui o listaClientes.remove(...))
    // Os equipamentos/OS do cliente devem ser removidos antes (OrdemServicoDAO.excluirPorCpf)
    public void excluir(String cpf) {
        String sql = "DELETE FROM clientes WHERE cpf = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir cliente: " + e.getMessage(), e);
        }
    }
}
