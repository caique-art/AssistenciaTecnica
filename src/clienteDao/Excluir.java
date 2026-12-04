
package clienteDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import sql.Conection;

public class Excluir {
	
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
