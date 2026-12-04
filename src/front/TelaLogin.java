package front;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import clienteDao.ClienteDAO;
import funcionarioDao.FuncionarioDAO;
import login.Clientes;
import login.Funcionario;

/**
 * Tela de acesso: cliente entra com CPF + senha e funcionário entra
 * com nº de funcionário + senha.
 */
public class TelaLogin extends JPanel {

	private final TelaPrincipal tela;
	private final ClienteDAO clienteDAO = new ClienteDAO();
	private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();

	private final JRadioButton opCliente = new JRadioButton("Cliente", true);
	private final JRadioButton opFuncionario = new JRadioButton("Funcionário");
	private final JLabel lblSubtitulo = Estilo.texto("Entre com o seu CPF e senha para continuar.");
	private final JLabel lblIdentificador = Estilo.rotulo("CPF");

	private final JTextField campoIdentificador = Estilo.campoTexto();
	private final JPasswordField campoSenha = Estilo.campoSenha();
	private final JButton botaoEntrar = Estilo.botao("Entrar");

	public TelaLogin(TelaPrincipal tela) {
		super(new GridLayout(1, 2));
		this.tela = tela;

		add(criarLadoMarca());
		add(criarLadoFormulario());

		botaoEntrar.addActionListener(e -> entrar());
		// Enter em qualquer campo também faz login
		campoIdentificador.addActionListener(e -> entrar());
		campoSenha.addActionListener(e -> entrar());
	}

	public void limpar() {
		campoIdentificador.setText("");
		campoSenha.setText("");
		SwingUtilities.invokeLater(campoIdentificador::requestFocusInWindow);
	}

	private void atualizarModoLogin() {
		if (opCliente.isSelected()) {
			lblIdentificador.setText("CPF");
			lblSubtitulo.setText("Entre com o seu CPF e senha para continuar.");
		} else {
			lblIdentificador.setText("Nº de funcionário ou CPF");
			lblSubtitulo.setText("Entre com o seu nº de funcionário/CPF e senha.");
		}
		//campoIdentificador.setText("");
		//campoSenha.setText("");
		campoIdentificador.requestFocusInWindow();
	}

	private void entrar() {
		String identificador = campoIdentificador.getText().trim();
		String senha = new String(campoSenha.getPassword());

		if (opCliente.isSelected()) {
			if (identificador.isEmpty()) {
				Mensagens.aviso(this, "Informe o CPF.");
				return;
			}
			if (senha.isEmpty()) {
				Mensagens.aviso(this, "Informe a senha.");
				return;
			}

			Mensagens.executar(this, () -> {
				Clientes cliente = clienteDAO.buscar(identificador);
				if (cliente == null) {
					Mensagens.erro(this, "CPF não encontrado!");
					return;
				}
				if (senha.equals(cliente.getSenha())) {
					tela.entrarComoCliente(cliente);
				} else {
					Mensagens.erro(this, "Senha incorreta!");
					campoSenha.setText("");
					campoSenha.requestFocusInWindow();
				}
			});
		} else {
			if (identificador.isEmpty()) {
				Mensagens.aviso(this, "Informe o nº de funcionário/CPF.");
				return;
			}
			if (senha.isEmpty()) {
				Mensagens.aviso(this, "Informe a senha.");
				return;
			}

			int numero;
			try {
				numero = Integer.parseInt(identificador);
				Mensagens.executar(this, () -> {
					Funcionario funcionario = funcionarioDAO.buscarPorNumero(numero);
					Funcionario funcionarioCpf = funcionarioDAO.buscarPorCpf(numero);
					if (funcionario == null && funcionarioCpf==null) {
						Mensagens.erro(this, "Funcionário não encontrado!");
						return;
					}
					if (senha.equals(funcionario.getSenha())) {
						tela.entrarComoFuncionario(funcionario);
					} else {
						Mensagens.erro(this, "Senha incorreta!");
						campoSenha.setText("");
						campoSenha.requestFocusInWindow();
					}
				});
				
			} catch (NumberFormatException e) {
				Mensagens.aviso(this, "O número de funcionário deve conter apenas números.");
				campoIdentificador.requestFocusInWindow();
				return;
			}

			
		}
	}

	// ---------- Montagem da tela ----------

	private JComponent criarLadoMarca() {
		JPanel painel = new JPanel(new GridBagLayout()) {
			@Override
			protected void paintComponent(Graphics g) {
				Graphics2D g2 = (Graphics2D) g;
				g2.setPaint(new GradientPaint(0, 0, Estilo.PRIMARIA, getWidth(), getHeight(), Estilo.PRIMARIA_CLARA));
				g2.fillRect(0, 0, getWidth(), getHeight());
			}
		};

		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));

		JLabel icone = new JLabel("\u2692"); // ⚒ (ferramentas)
		icone.setFont(icone.getFont().deriveFont(56f));
		icone.setForeground(Color.WHITE);

		JLabel titulo = new JLabel("Assistência Técnica");
		titulo.setFont(Estilo.TITULO_GRANDE);
		titulo.setForeground(Color.WHITE);

		JLabel descricao = new JLabel("Central de atendimento e ordens de serviço");
		descricao.setFont(Estilo.SUBTITULO.deriveFont(15f));
		descricao.setForeground(new Color(0xBFDBFE));

		textos.add(icone);
		textos.add(Box.createVerticalStrut(12));
		textos.add(titulo);
		textos.add(Box.createVerticalStrut(6));
		textos.add(descricao);
		textos.add(Box.createVerticalStrut(28));
		textos.add(item("Cadastre clientes e equipamentos"));
		textos.add(item("Abra e acompanhe ordens de serviço"));
		textos.add(item("Atualize o status de cada reparo"));

		painel.add(textos);
		return painel;
	}

	private JLabel item(String texto) {
		JLabel label = new JLabel("\u2022  " + texto);
		label.setFont(Estilo.NORMAL.deriveFont(14f));
		label.setForeground(Color.WHITE);
		label.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
		return label;
	}

	private JComponent criarLadoFormulario() {
		JPanel fundo = new JPanel(new GridBagLayout());
		fundo.setBackground(Estilo.FUNDO);

		JPanel cartao = new JPanel(new BorderLayout(0, 16));
		cartao.setBackground(Estilo.CARTAO);
		cartao.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDA),
				BorderFactory.createEmptyBorder(32, 32, 28, 32)));

		JPanel topo = new JPanel();
		topo.setOpaque(false);
		topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
		JLabel titulo = new JLabel("Bem-vindo!");
		titulo.setFont(Estilo.TITULO);
		titulo.setForeground(Estilo.TEXTO);
		topo.add(titulo);
		topo.add(Box.createVerticalStrut(4));
		topo.add(lblSubtitulo);
		topo.add(Box.createVerticalStrut(12));
		topo.add(criarSeletorTipo());
		cartao.add(topo, BorderLayout.NORTH);

		Formulario form = new Formulario();
		form.adicionar(lblIdentificador, campoIdentificador);
		form.adicionar("Senha", campoSenha);
		cartao.add(form, BorderLayout.CENTER);

		JButton botaoCliente = Estilo.botaoSecundario("Sou cliente novo");
		botaoCliente.addActionListener(
				e -> new DialogCadastroCliente(SwingUtilities.getWindowAncestor(this)).setVisible(true));

		JButton botaoFuncionario = Estilo.botaoSecundario("Novo funcionário");
		botaoFuncionario.addActionListener(
				e -> new DialogCadastroFuncionario(SwingUtilities.getWindowAncestor(this)).setVisible(true));

		JPanel baixo = new JPanel(new BorderLayout(0, 16));
		baixo.setOpaque(false);
		baixo.add(botaoEntrar, BorderLayout.NORTH);

		JPanel cadastro = new JPanel(new BorderLayout(0, 8));
		cadastro.setOpaque(false);
		JLabel naoTem = Estilo.texto("Ainda não tem cadastro?");
		naoTem.setHorizontalAlignment(JLabel.CENTER);
		cadastro.add(naoTem, BorderLayout.NORTH);
		JPanel botoes = new JPanel(new GridLayout(1, 2, 8, 0));
		botoes.setOpaque(false);
		botoes.add(botaoCliente);
		botoes.add(botaoFuncionario);
		cadastro.add(botoes, BorderLayout.CENTER);
		baixo.add(cadastro, BorderLayout.CENTER);

		cartao.add(baixo, BorderLayout.SOUTH);

		Dimension pref = cartao.getPreferredSize();
		cartao.setPreferredSize(new Dimension(Math.max(380, pref.width), pref.height));

		fundo.add(cartao);
		return fundo;
	}

	private JPanel criarSeletorTipo() {
		ButtonGroup grupo = new ButtonGroup();
		JPanel seletor = new JPanel(new GridLayout(1, 2, 8, 0));
		seletor.setOpaque(false);
		seletor.setAlignmentX(LEFT_ALIGNMENT);

		for (JRadioButton op : new JRadioButton[] { opCliente, opFuncionario }) {
			op.setFont(Estilo.NEGRITO);
			op.setForeground(Estilo.TEXTO);
			op.setOpaque(false);
			op.setFocusPainted(false);
			op.addActionListener(e -> atualizarModoLogin());
			grupo.add(op);
			seletor.add(op);
		}
		return seletor;
	}
}
