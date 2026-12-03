package clienteDao;

import java.util.ArrayList;

import login.Clientes;

public class ClienteDAO {
	
	Inserir inserir;
	BuscarPorCpf busca;
	Excluir excluir;
	ListarTodos listar;
	ArrayList<Clientes> lista;
	
	public void Inserir(Clientes cliente) {
		inserir.inserir(cliente);
	}
	
	public Clientes buscar(String cpf) {
		return busca.buscarPorCpf(cpf);
	}
	
	public ArrayList<Clientes> listar(ArrayList<Clientes> lista) {
		this.lista=lista;
		return listar.listarTodos(lista);
	}
	
	public void excluir(String cpf) {
		excluir.excluir(cpf);
	}

}
