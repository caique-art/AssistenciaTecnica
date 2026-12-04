package ordemServicoDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import OrdemServico.OrdemServico;
import sql.Conection;

public class Atualizar {

    public void atualizar(OrdemServico os) {
        String sql = "UPDATE ordens_servico SET produto = ?, marca = ?, modelo = ?, servico = ?, defeito = ?, status = ? "
                + "WHERE id = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, os.getProduto());
            stmt.setString(2, os.getMarca());
            stmt.setString(3, os.getModelo());
            stmt.setString(4, os.getServico());
            stmt.setString(5, os.getDefeito());
            stmt.setString(6, os.getStatus().name());
            stmt.setInt(7, os.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar ordem de serviço: " + e.getMessage(), e);
        }
    }
}
