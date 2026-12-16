package ordemServicoDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import OrdemServico.OrdemServico;
import OrdemServico.Status;
import login.Clientes;
import sql.Conection;

public class ListarPorCpf {

    public ArrayList<OrdemServico> listarPorCpf(String cpf) {
        ArrayList<OrdemServico> lista = new ArrayList<>();
        String sql = "SELECT os.id, os.produto, os.marca, os.modelo, os.servico, os.defeito, os.status, "
                + "c.cpf, c.nome, c.telefone, c.email "
                + "FROM ordens_servico os "
                + "INNER JOIN clientes c ON c.cpf = os.cpf_cliente "
                + "WHERE os.cpf_cliente = ? "
                + "ORDER BY os.id";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(montarOrdem(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar ordens de serviço: " + e.getMessage(), e);
        }
        return lista;
    }

    // Converte a linha atual do ResultSet em um objeto OrdemServico
    private OrdemServico montarOrdem(ResultSet rs) throws SQLException {
        Clientes cliente = new Clientes(
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("telefone"),
                rs.getString("email")
        );

        OrdemServico os = new OrdemServico(
                rs.getString("produto"),
                rs.getString("marca"),
                rs.getString("modelo"),
                cliente
        );
        int id = rs.getInt("id");
        os.setId(id);
        os.setServico(rs.getString("servico"));
        os.setDefeito(rs.getString("defeito"));
        String valorStatus = rs.getString("status");
        try {
            os.setStatus(Status.doNome(valorStatus));
        } catch (IllegalArgumentException e) {
            throw new SQLException("A OS nº " + id + " possui status inválido no banco (" + valorStatus + ").", e);
        }
        return os;
    }
}
