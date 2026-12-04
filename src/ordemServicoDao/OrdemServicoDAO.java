package ordemServicoDao;

import java.util.ArrayList;

import OrdemServico.OrdemServico;

public class OrdemServicoDAO {

    private final Inserir inserir = new Inserir();
    private final ListarPorCpf listarPorCpf = new ListarPorCpf();
    private final Atualizar atualizar = new Atualizar();
    private final Excluir excluir = new Excluir();
    private final ExcluirPorCpf excluirPorCpf = new ExcluirPorCpf();

    public void inserir(OrdemServico os) {
        inserir.inserir(os);
    }

    public ArrayList<OrdemServico> listarPorCpf(String cpf) {
        return listarPorCpf.listarPorCpf(cpf);
    }

    public void atualizar(OrdemServico os) {
        atualizar.atualizar(os);
    }

    public void excluir(int id) {
        excluir.excluir(id);
    }

    public void excluirPorCpf(String cpf) {
        excluirPorCpf.excluirPorCpf(cpf);
    }
}
