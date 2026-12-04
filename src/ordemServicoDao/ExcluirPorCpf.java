package ordemServicoDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import sql.Conection;

public class ExcluirPorCpf {

    public void excluirPorCpf(String cpf) {
        String sql = "DELETE FROM ordens_servico WHERE cpf_cliente = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir equipamentos do cliente: " + e.getMessage(), e);
        }
    }
}
