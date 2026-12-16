package front;

import java.awt.Window;
import java.util.Arrays;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import login.Funcionario;
import clienteDao.ClienteDAO;
import funcionarioDao.FuncionarioDAO;
import util.Validacao;

/** Janela de cadastro de funcionário. Exige a senha de acesso da empresa. */
public class DialogCadastroFuncionario extends DialogBase {

	// Código exigido para autorizar o cadastro (e a exclusão) de funcionários
	static final String SENHA_ACESSO = "240623";

	private final ClienteDAO clienteDAO = new ClienteDAO();
	private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

	private final JPasswordField campoSenhaAcesso = Estilo.campoSenha();
	private final JTextField campoNome = Estilo.campoTexto();
	private final JTextField campoCpf = Estilo.campoTexto();
	private final JTextField campoTelefone = Estilo.campoTexto();
	private final JTextField campoEmail = Estilo.campoTexto();
	private final JTextField campoNumero = Estilo.campoTexto();
	private final JPasswordField campoSenha = Estilo.campoSenha();
	private final JPasswordField campoConfirmacao = Estilo.campoSenha();

	public DialogCadastroFuncionario(Window dono) {
		super(dono, "Cadastrar funcionário", "Somente com a senha de acesso da assistência");

		Formulario form = new Formulario();
		form.adicionar("Senha de acesso *", campoSenhaAcesso);
		form.adicionar("Nome completo *", campoNome);
		form.adicionarDupla("CPF *", campoCpf, "Nº de funcionário *", campoNumero);
		form.adicionarDupla("Telefone", campoTelefone, "E-mail", campoEmail);
		form.adicionarDupla("Crie sua senha *", campoSenha, "Confirme a senha *", campoConfirmacao);
		form.adicionarDica("* Campos obrigatórios");

		JButton salvar = Estilo.botaoSucesso("Salvar");
		JButton cancelar = Estilo.botaoSecundario("Cancelar");
		salvar.addActionListener(e -> salvar());
		cancelar.addActionListener(e -> dispose());

		montar(form, salvar, cancelar);
	}

	private void salvar() {
		if (!SENHA_ACESSO.equals(new String(campoSenhaAcesso.getPassword()))) {
			Mensagens.erro(this, "Senha de acesso incorreta!");
			return;
		}

		final String nome = campoNome.getText().trim();
		final String cpf = campoCpf.getText().trim();
		final String telefone = campoTelefone.getText().trim();
		final String email = campoEmail.getText().trim();
		char[] senha = campoSenha.getPassword();
		final String numero = campoNumero.getText().trim();

		if (nome.isEmpty() || cpf.isEmpty() || numero.isEmpty() || senha.length == 0) {
			Mensagens.aviso(this, "Preencha todos os campos obrigatórios.");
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
		if (!Validacao.numeroFuncionarioValido(numero)) {
			Mensagens.aviso(this,
					"O número de funcionário deve ser um inteiro positivo de até 9 dígitos, sem sinais nem zeros à esquerda.");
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
			if (funcionarioDAO.buscarPorCpfFlexivel(cpfDigitos) != null
					|| clienteDAO.buscarPorCpfFlexivel(cpfDigitos) != null) {
				return "Cpf já existe!";
			}
			if (funcionarioDAO.buscarPorNumero(numero) != null) {
				return "Número de funcionário já existe!";
			}

			Funcionario funcionario = new Funcionario(nome, cpfDigitos, telefone, email, numero, senhaTexto);
			funcionarioDAO.inserir(funcionario);
			return null;
		}, erro -> {
			if (erro != null) {
				Mensagens.aviso(this, erro);
				return;
			}
			Mensagens.sucesso(this, "Funcionário cadastrado com sucesso.\nSeja bem vindo :D");
			dispose();
		});
	}
}
