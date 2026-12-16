package front;

import java.awt.Window;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import login.Clientes;
import clienteDao.ClienteDAO;
import funcionarioDao.FuncionarioDAO;
import util.Validacao;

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
		final String nome = campoNome.getText().trim();
		final String cpf = campoCpf.getText().trim();
		final String telefone = campoTelefone.getText().trim();
		final String email = campoEmail.getText().trim();
		char[] senha = campoSenha.getPassword();

		if (nome.isEmpty() || cpf.isEmpty() || senha.length == 0) {
			Mensagens.aviso(this, "Preencha o nome, o CPF e a senha.");
			return;
		}
		if (Validacao.excede(nome, Validacao.MAX_NOME)) {
			Mensagens.aviso(this, "O nome deve ter no máximo " + Validacao.MAX_NOME + " caracteres.");
			return;
		}
		if (!Validacao.cpfValido(cpf)) {
			Mensagens.aviso(this, "CPF inválido. Informe um CPF com 11 dígitos válidos.");
			return;
		}
		if (Validacao.excede(telefone, Validacao.MAX_TELEFONE)) {
			Mensagens.aviso(this, "O telefone deve ter no máximo " + Validacao.MAX_TELEFONE + " caracteres.");
			return;
		}
		if (Validacao.excede(email, Validacao.MAX_EMAIL)) {
			Mensagens.aviso(this, "O e-mail deve ter no máximo " + Validacao.MAX_EMAIL + " caracteres.");
			return;
		}
		if (senha.length > Validacao.MAX_SENHA) {
			Mensagens.aviso(this, "A senha deve ter no máximo " + Validacao.MAX_SENHA + " caracteres.");
			return;
		}
		if (!Arrays.equals(senha, campoConfirmacao.getPassword())) {
			Mensagens.aviso(this, "As senhas não conferem.");
			return;
		}

		final String cpfDigitos = Validacao.somenteDigitos(cpf);
		final String senhaTexto = new String(senha);

		Mensagens.executarAcao(this, () -> {
			if (clienteDAO.buscarPorCpfFlexivel(cpfDigitos) != null
					|| funcionarioDAO.buscarPorCpfFlexivel(cpfDigitos) != null) {
				return false;
			}

			Clientes cliente = new Clientes(nome, cpfDigitos, telefone, email, senhaTexto);
			clienteDAO.Inserir(cliente);
			return true;
		}, cadastrado -> {
			if (!cadastrado) {
				Mensagens.aviso(this, "Cpf já existe!");
				return;
			}
			salvo = true;
			Mensagens.sucesso(this, "Cliente cadastrado com sucesso.");
			dispose();
		});
	}
}
