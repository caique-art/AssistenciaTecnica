package ordemServicoDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import sql.Conection;

public class Excluir {

    public void excluir(int id) {
        String sql = "DELETE FROM ordens_servico WHERE id = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir equipamento: " + e.getMessage(), e);
        }
    }
}
