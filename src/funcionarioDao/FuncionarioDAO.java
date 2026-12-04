package funcionarioDao;

import java.util.ArrayList;

import login.Funcionario;

public class FuncionarioDAO {

    private final Inserir inserir = new Inserir();
    private final BuscarPorCpf busca = new BuscarPorCpf();
    private final ListarTodos listar = new ListarTodos();

    public void inserir(Funcionario funcionario) {
        inserir.inserir(funcionario);
    }

    public Funcionario buscarPorCpf(String cpf) {
        return busca.buscarPorCpf(cpf);
    }

    public ArrayList<Funcionario> listarTodos() {
        return listar.listarTodos();
    }
}
