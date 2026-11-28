//FAÇA LOGO AS ALTERAÇÕES, E SEM A IA
package sql;

import login.Funcionario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class FuncionarioDAO {

    // CADASTRAR (substitui o listaFuncionario.add(...))
    public void inserir(Funcionario funcionario) {
        String sql = "INSERT INTO funcionarios (cpf, nome, telefone, email, numero_funcionario, senha) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, funcionario.getCpf());
            stmt.setString(2, funcionario.getNome());
            stmt.setString(3, funcionario.getTelefone());
            stmt.setString(4, funcionario.getEmail());
            stmt.setInt(5, funcionario.getNumeroFuncionario());
            stmt.setString(6, funcionario.getSenha());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao cadastrar funcionário: " + e.getMessage(), e);
        }
    }

    // BUSCAR (substitui o for que percorria listaFuncionario)
    public Funcionario buscarPorCpf(String cpf) {
        String sql = "SELECT cpf, nome, telefone, email, numero_funcionario, senha FROM funcionarios WHERE cpf = ?";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setString(1, cpf);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return montarFuncionario(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar funcionário: " + e.getMessage(), e);
        }
        return null;
    }

    // LISTAR (aqui o ArrayList continua sendo usado!)
    public ArrayList<Funcionario> listarTodos() {
        ArrayList<Funcionario> lista = new ArrayList<>();
        String sql = "SELECT cpf, nome, telefone, email, numero_funcionario, senha FROM funcionarios";

        try (Connection con = Conection.getConnection();
             PreparedStatement stmt = con.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                lista.add(montarFuncionario(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar funcionários: " + e.getMessage(), e);
        }
        return lista;
    }

    // Converte a linha atual do ResultSet em um objeto Funcionario
    private Funcionario montarFuncionario(ResultSet rs) throws SQLException {
        return new Funcionario(
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("telefone"),
                rs.getString("email"),
                rs.getInt("numero_funcionario"),
                rs.getString("senha")
        );
    }
}
