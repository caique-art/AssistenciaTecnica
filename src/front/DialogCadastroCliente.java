package front;

import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JTextField;

import login.Clientes;
import clienteDao.ClienteDAO;
import funcionarioDao.FuncionarioDAO;

/** Janela de cadastro de cliente. */
public class DialogCadastroCliente extends DialogBase {

	private final ClienteDAO clienteDAO = new ClienteDAO();
	private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

	private final JTextField campoNome = Estilo.campoTexto();
	private final JTextField campoCpf = Estilo.campoTexto();
	private final JTextField campoTelefone = Estilo.campoTexto();
	private final JTextField campoEmail = Estilo.campoTexto();

	private boolean salvo = false;

	public DialogCadastroCliente(Window dono) {
		super(dono, "Cadastrar cliente", "Preencha os dados do novo cliente");

		Formulario form = new Formulario();
		form.adicionar("Nome completo *", campoNome);
		form.adicionar("CPF *", campoCpf);
		form.adicionarDupla("Telefone", campoTelefone, "E-mail", campoEmail);
		form.adicionarDica("* Campos obrigatórios");

		JButton salvar = Estilo.botaoSucesso("Salvar");
		JButton cancelar = Estilo.botaoSecundario("Cancelar");
		salvar.addActionListener(e -> salvar());
		cancelar.addActionListener(e -> dispose());

		montar(form, salvar, cancelar);
	}

	/** Indica se o cliente foi cadastrado (para a tela de origem recarregar a lista). */
	public boolean isSalvo() {
		return salvo;
	}

	private void salvar() {
		String nome = campoNome.getText().trim();
		String cpf = campoCpf.getText().trim();

		if (nome.isEmpty() || cpf.isEmpty()) {
			Mensagens.aviso(this, "Preencha o nome e o CPF.");
			return;
		}

		Mensagens.executar(this, () -> {
			if (clienteDAO.buscarPorCpf(cpf) != null || funcionarioDAO.buscarPorCpf(cpf) != null) {
				Mensagens.aviso(this, "Cpf já existe!");
				return;
			}

			Clientes cliente = new Clientes(nome, cpf, campoTelefone.getText().trim(), campoEmail.getText().trim());
			clienteDAO.inserir(cliente);
			salvo = true;
			Mensagens.sucesso(this, "Cliente cadastrado com sucesso.");
			dispose();
		});
	}
}
