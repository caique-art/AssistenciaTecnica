package funcionarioDao;

import java.util.ArrayList;

import login.Funcionario;

public class FuncionarioDAO {

    private final Inserir inserir = new Inserir();
    private final BuscarPorCpf busca = new BuscarPorCpf();
    private final BuscarPorNumero buscaNumero = new BuscarPorNumero();
    private final ListarTodos listar = new ListarTodos();
    private final Excluir excluir = new Excluir();

    public void inserir(Funcionario funcionario) {
        inserir.inserir(funcionario);
    }

    public Funcionario buscarPorCpf(String numero) {
        return busca.buscarPorCpf(numero);
    }

    public Funcionario buscarPorNumero(String numero) {
        return buscaNumero.buscarPorNumero(numero);
    }

    public ArrayList<Funcionario> listarTodos() {
        return listar.listarTodos();
    }

    public void excluir(String cpf) {
        excluir.excluir(cpf);
    }
}
