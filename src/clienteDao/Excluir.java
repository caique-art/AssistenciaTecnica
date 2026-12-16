package clienteDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import sql.Conection;

public class Excluir {

    public void excluir(String cpf) {
        String sqlOs = "DELETE FROM ordens_servico WHERE cpf_cliente = ?";
        String sqlCliente = "DELETE FROM clientes WHERE cpf = ?";

        try (Connection con = Conection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement stmtOs = con.prepareStatement(sqlOs);
                 PreparedStatement stmtCliente = con.prepareStatement(sqlCliente)) {

                stmtOs.setString(1, cpf);
                stmtOs.executeUpdate();

                stmtCliente.setString(1, cpf);
                stmtCliente.executeUpdate();

                con.commit();
            } catch (SQLException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackEx) {
                    e.addSuppressed(rollbackEx);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir cliente: " + e.getMessage(), e);
        }
    }
}
