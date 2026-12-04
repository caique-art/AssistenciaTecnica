package clienteDao;

import java.util.ArrayList;

import login.Clientes;

public class ClienteDAO {

    private final Inserir inserir = new Inserir();
    private final BuscarPorCpf busca = new BuscarPorCpf();
    private final ListarTodos listar = new ListarTodos();
    private final Excluir excluir = new Excluir();

    public void inserir(Clientes cliente) {
        inserir.inserir(cliente);
    }

    public Clientes buscarPorCpf(String cpf) {
        return busca.buscarPorCpf(cpf);
    }

    public ArrayList<Clientes> listarTodos() {
        return listar.listarTodos();
    }

    public void excluir(String cpf) {
        excluir.excluir(cpf);
    }
}
