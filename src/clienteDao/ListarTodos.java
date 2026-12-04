package clienteDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import login.Clientes;
import sql.Conection;

public class ListarTodos {
	ArrayList<Clientes> lista = new ArrayList<>();
	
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


}
