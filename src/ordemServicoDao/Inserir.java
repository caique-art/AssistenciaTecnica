package ordemServicoDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import OrdemServico.OrdemServico;
import sql.Conection;

public class Inserir {

    // Depois de inserir, o id gerado pelo banco é colocado no próprio objeto.
    public void inserir(OrdemServico os) {
        String sql = "INSERT INTO ordens_servico (cpf_cliente, produto, marca, modelo, servico, defeito, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, os.getCliente().getCpf());
            stmt.setString(2, os.getProduto());
            stmt.setString(3, os.getMarca());
            stmt.setString(4, os.getModelo());
            stmt.setString(5, os.getServico());
            stmt.setString(6, os.getDefeito());
            stmt.setString(7, os.getStatus().name());

            stmt.executeUpdate();

            try (ResultSet chaves = stmt.getGeneratedKeys()) {
                if (chaves.next()) {
                    os.setId(chaves.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar equipamento: " + e.getMessage(), e);
        }
    }
}
