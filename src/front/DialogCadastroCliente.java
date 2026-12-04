package front;

import java.awt.Window;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JPasswordField;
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
	private final JPasswordField campoSenha = Estilo.campoSenha();
	private final JPasswordField campoConfirmacao = Estilo.campoSenha();

	private boolean salvo = false;

	public DialogCadastroCliente(Window dono) {
		super(dono, "Cadastrar cliente", "Preencha os dados do novo cliente");

		Formulario form = new Formulario();
		form.adicionar("Nome completo *", campoNome);
		form.adicionar("CPF *", campoCpf);
		form.adicionarDupla("Telefone", campoTelefone, "E-mail", campoEmail);
		form.adicionarDupla("Crie sua senha *", campoSenha, "Confirme a senha *", campoConfirmacao);
		form.adicionarDica("* Campos obrigatórios. A senha será usada para entrar no sistema.");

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
		char[] senha = campoSenha.getPassword();

		if (nome.isEmpty() || cpf.isEmpty() || senha.length == 0) {
			Mensagens.aviso(this, "Preencha o nome, o CPF e a senha.");
			return;
		}

		if (!Arrays.equals(senha, campoConfirmacao.getPassword())) {
			Mensagens.aviso(this, "As senhas não conferem.");
			return;
		}

		Mensagens.executar(this, () -> {
			int numero = Integer.parseInt(cpf);
			if (clienteDAO.buscar(cpf) != null || funcionarioDAO.buscarPorCpf(numero) != null) {
				Mensagens.aviso(this, "Cpf já existe!");
				return;
			}

			Clientes cliente = new Clientes(nome, cpf, campoTelefone.getText().trim(), campoEmail.getText().trim(),
					new String(senha));
			clienteDAO.Inserir(cliente);
			salvo = true;
			Mensagens.sucesso(this, "Cliente cadastrado com sucesso.");
			dispose();
		});
	}
}
