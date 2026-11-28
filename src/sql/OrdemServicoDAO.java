package sql;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import OrdemServico.OrdemServico;
import OrdemServico.Status;
import login.Clientes;

public class OrdemServicoDAO {

    // CADASTRAR EQUIPAMENTO (substitui o listaOrdens.add(...))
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

    // LISTAR POR CLIENTE (substitui o for que filtrava listaOrdens pelo CPF)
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

    // ATUALIZAR (usado ao abrir a OS e ao alterar o status)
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

    // EXCLUIR UM EQUIPAMENTO (substitui o listaOrdens.remove(...))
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

    // EXCLUIR TODOS OS EQUIPAMENTOS DE UM CLIENTE (substitui o listaOrdens.removeAll(...))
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
        os.setId(rs.getInt("id"));
        os.setServico(rs.getString("servico"));
        os.setDefeito(rs.getString("defeito"));
        os.setStatus(Status.valueOf(rs.getString("status")));
        return os;
    }
}
