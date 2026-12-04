package front;

import java.awt.Window;
import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import login.Funcionario;
import clienteDao.ClienteDAO;
import funcionarioDao.FuncionarioDAO;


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

		String nome = campoNome.getText().trim();
		String cpf = campoCpf.getText().trim();
		char[] senha = campoSenha.getPassword();

		if (nome.isEmpty() || cpf.isEmpty() || campoNumero.getText().isBlank() || senha.length == 0) {
			Mensagens.aviso(this, "Preencha todos os campos obrigatórios.");
			return;
		}

		if (!Arrays.equals(senha, campoConfirmacao.getPassword())) {
			Mensagens.aviso(this, "As senhas não conferem.");
			return;
		}

		int numero;
		try {
			numero = Integer.parseInt(campoNumero.getText().trim());
			
		} catch (NumberFormatException e) {
			Mensagens.aviso(this, "O número de funcionário deve conter apenas números.");
			return;
		}

		Mensagens.executar(this, () -> {
			int cpf2 = Integer.parseInt(cpf);
			if (funcionarioDAO.buscarPorCpf(cpf2) != null || clienteDAO.buscar(cpf) != null) {
				Mensagens.aviso(this, "Cpf já existe!");
				return;
			}
			if (funcionarioDAO.buscarPorNumero(numero) != null) {
				Mensagens.aviso(this, "Número de funcionário já existe!");
				return;
			}

			Funcionario funcionario = new Funcionario(nome, cpf, campoTelefone.getText().trim(),
					campoEmail.getText().trim(), campoNumero.getText().trim(), new String(senha));
			funcionarioDAO.inserir(funcionario);
			Mensagens.sucesso(this, "Funcionário cadastrado com sucesso.\nSeja bem vindo :D");
			dispose();
		});
	}
}
