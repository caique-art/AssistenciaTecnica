package clienteDao;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

import login.Clientes;
import util.Validacao;

public class ClienteDAO {

    private final Inserir inserir = new Inserir();
    private final BuscarPorCpf busca = new BuscarPorCpf();
    private final ListarTodos listar = new ListarTodos();
    private final Excluir excluir = new Excluir();

    public void Inserir(Clientes cliente) {
        inserir.inserir(cliente);
    }

    public Clientes buscar(String cpf) {
        return busca.buscarPorCpf(cpf);
    }

    public Clientes buscarPorCpfFlexivel(String entrada) {
        if (entrada == null) {
            return null;
        }
        Set<String> candidatos = new LinkedHashSet<>();
        String digitos = Validacao.somenteDigitos(entrada);
        if (!digitos.isEmpty()) {
            candidatos.add(digitos);
            if (digitos.length() == 11) {
                candidatos.add(Validacao.formatarCpf(digitos));
            }
        }
        String bruto = entrada.trim();
        if (!bruto.isEmpty()) {
            candidatos.add(bruto);
        }
        for (String candidato : candidatos) {
            Clientes cliente = busca.buscarPorCpf(candidato);
            if (cliente != null) {
                return cliente;
            }
        }
        return null;
    }

    public ArrayList<Clientes> listar() {
        return listar.listarTodos();
    }

    public void excluir(String cpf) {
        excluir.excluir(cpf);
    }
}
