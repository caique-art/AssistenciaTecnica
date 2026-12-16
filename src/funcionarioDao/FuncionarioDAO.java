package funcionarioDao;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;

import login.Funcionario;
import util.Validacao;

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

    public Funcionario buscarPorCpfFlexivel(String entrada) {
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
            Funcionario funcionario = busca.buscarPorCpf(candidato);
            if (funcionario != null) {
                return funcionario;
            }
        }
        return null;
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
