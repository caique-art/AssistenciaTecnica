package front;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import login.Clientes;
import login.Funcionario;
import sql.Conection;

/**
 * Janela principal do sistema. Troca entre a tela de login,
 * a área do cliente e o painel do funcionário (CardLayout).
 */
public class TelaPrincipal extends JFrame {

	private static final String LOGIN = "login";
	private static final String AREA = "area";

	private final CardLayout cartoes = new CardLayout();
	private final JPanel conteudo = new JPanel(cartoes);
	private final TelaLogin telaLogin;
	private JPanel areaAtual;

	public TelaPrincipal() {
		super("Assistência Técnica");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(960, 620));
		setSize(1180, 720);
		setLocationRelativeTo(null);

		telaLogin = new TelaLogin(this);
		conteudo.add(telaLogin, LOGIN);
		setContentPane(conteudo);
	}

	/** Ponto de entrada da interface gráfica (chamado pelo Main). */
	public static void iniciar() {
		String erroConexao = null;
		try (Connection con = Conection.getConnection()) {
			if (!con.isValid(5)) {
				erroConexao = "A conexão com o banco não está ativa.";
			}
		} catch (SQLException e) {
			erroConexao = Mensagens.mensagemDe(e);
		}

		final String erroFinal = erroConexao;
		SwingUtilities.invokeLater(() -> {
			Estilo.aplicarLookAndFeel();
			if (erroFinal != null) {
				Mensagens.erro(null, "Não foi possível conectar ao banco de dados.\n\n" + erroFinal
						+ "\n\nVerifique se o MySQL está rodando e se a senha em sql/Conection.java está correta.");
				System.exit(1);
			}
			new TelaPrincipal().setVisible(true);
		});
	}

	public void mostrarLogin() {
		if (areaAtual != null) {
			conteudo.remove(areaAtual);
			areaAtual = null;
		}
		telaLogin.limpar();
		cartoes.show(conteudo, LOGIN);
		setTitle("Assistência Técnica");
	}

	public void entrarComoCliente(Clientes cliente) {
		PainelCliente painel = new PainelCliente(this, cliente);
		trocarArea(painel);
		painel.carregar();
		setTitle("Assistência Técnica — " + cliente.getNome());
	}

	public void entrarComoFuncionario(Funcionario funcionario) {
		PainelFuncionario painel = new PainelFuncionario(this, funcionario);
		trocarArea(painel);
		painel.carregarClientes();
		setTitle("Assistência Técnica — Funcionário: " + funcionario.getNome());
	}

	private void trocarArea(JPanel novaArea) {
		if (areaAtual != null) {
			conteudo.remove(areaAtual);
		}
		areaAtual = novaArea;
		conteudo.add(novaArea, AREA);
		cartoes.show(conteudo, AREA);
	}
}
