package front;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import OrdemServico.OrdemServico;
import OrdemServico.Status;
import login.Clientes;
import clienteDao.ClienteDAO;
import ordemServicoDao.OrdemServicoDAO;

/**
 * Área do cliente: resumo, lista dos equipamentos/OS, abertura de OS
 * e exclusão do próprio cadastro.
 */
public class PainelCliente extends JPanel {

	private final TelaPrincipal tela;
	private final Clientes cliente;
	private final ClienteDAO clienteDAO = new ClienteDAO();
	private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();

	private final ModeloTabelaOS modeloOS = new ModeloTabelaOS();
	private final JTable tabelaOS = new JTable(modeloOS);

	private final JLabel lblTotal = numeroResumo(Estilo.PRIMARIA_CLARA);
	private final JLabel lblAndamento = numeroResumo(Estilo.ALERTA);
	private final JLabel lblProntos = numeroResumo(Estilo.SUCESSO);

	private final JButton btnAbrirOS = Estilo.botaoSucesso("Abrir ordem de serviço");

	public PainelCliente(TelaPrincipal tela, Clientes cliente) {
		super(new BorderLayout());
		this.tela = tela;
		this.cliente = cliente;
		setBackground(Estilo.FUNDO);

		JButton btnExcluir = Estilo.botaoCabecalho("Excluir meu cadastro");
		JButton btnSair = Estilo.botaoCabecalho("Sair");
		btnExcluir.addActionListener(e -> excluirCadastro());
		btnSair.addActionListener(e -> tela.mostrarLogin());

		add(Estilo.cabecalho("Minha área", "Olá, " + cliente.getNome() + "  •  CPF " + cliente.getCpf(),
				btnExcluir, btnSair), BorderLayout.NORTH);

		JPanel centro = new JPanel(new BorderLayout(0, 16));
		centro.setOpaque(false);
		centro.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		centro.add(criarResumo(), BorderLayout.NORTH);
		centro.add(criarListaEquipamentos(), BorderLayout.CENTER);
		add(centro, BorderLayout.CENTER);

		tabelaOS.getSelectionModel().addListSelectionListener(e -> atualizarBotaoAbrir());
		btnAbrirOS.addActionListener(e -> abrirOS());
		btnAbrirOS.setEnabled(false);
	}

	// ---------- Montagem da tela ----------

	private JComponent criarResumo() {
		JPanel resumo = new JPanel(new GridLayout(1, 3, 16, 0));
		resumo.setOpaque(false);
		resumo.add(cartaoResumo("Equipamentos cadastrados", lblTotal));
		resumo.add(cartaoResumo("Em andamento", lblAndamento));
		resumo.add(cartaoResumo("Prontos para retirada", lblProntos));
		return resumo;
	}

	private JComponent cartaoResumo(String titulo, JLabel numero) {
		JPanel cartao = Estilo.cartao(new BorderLayout(0, 4));
		cartao.add(Estilo.texto(titulo), BorderLayout.NORTH);
		cartao.add(numero, BorderLayout.CENTER);
		return cartao;
	}

	private static JLabel numeroResumo(Color cor) {
		JLabel label = new JLabel("0");
		label.setFont(Estilo.TITULO_GRANDE);
		label.setForeground(cor);
		return label;
	}

	private JComponent criarListaEquipamentos() {
		JPanel cartao = Estilo.cartao(new BorderLayout(0, 12));

		JPanel titulo = new JPanel(new BorderLayout());
		titulo.setOpaque(false);
		titulo.add(Estilo.tituloSecao("Meus equipamentos e ordens de serviço"), BorderLayout.WEST);
		JButton btnAtualizar = Estilo.botaoSecundario("Atualizar");
		btnAtualizar.addActionListener(e -> carregar());
		titulo.add(Estilo.linhaBotoes(FlowLayout.RIGHT, btnAtualizar), BorderLayout.EAST);
		cartao.add(titulo, BorderLayout.NORTH);

		Estilo.estilizarTabela(tabelaOS);
		tabelaOS.setDefaultRenderer(Status.class, new RenderizadorStatus());
		tabelaOS.getColumnModel().getColumn(0).setMaxWidth(70);
		tabelaOS.getColumnModel().getColumn(6).setPreferredWidth(220);
		cartao.add(Estilo.rolagem(tabelaOS), BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(12, 0));
		rodape.setOpaque(false);
		rodape.add(Estilo.texto("Selecione um equipamento para abrir uma ordem de serviço."), BorderLayout.CENTER);
		rodape.add(Estilo.linhaBotoes(FlowLayout.RIGHT, btnAbrirOS), BorderLayout.EAST);
		cartao.add(rodape, BorderLayout.SOUTH);
		return cartao;
	}

	// ---------- Dados ----------

	/** Busca no banco os equipamentos/OS do cliente e atualiza a tela. */
	public void carregar() {
		final String cpf = cliente.getCpf();
		Mensagens.executarConsulta(this, () -> ordemServicoDAO.listarPorCpf(cpf), ordens -> {
			modeloOS.setOrdens(ordens);
			atualizarResumo(ordens);
			atualizarBotaoAbrir();
		});
	}

	private void atualizarBotaoAbrir() {
		int linha = tabelaOS.getSelectedRow();
		boolean podeAbrir = linha >= 0 && modeloOS.getOrdem(linha).getStatus() == Status.NAO_ABERTA;
		btnAbrirOS.setEnabled(podeAbrir);
	}

	private void atualizarResumo(List<OrdemServico> ordens) {
		int andamento = 0;
		int prontos = 0;
		for (OrdemServico os : ordens) {
			if (os.getStatus() == Status.PRONTO_PARA_RETIRADA) {
				prontos++;
			} else if (os.getStatus() != Status.NAO_ABERTA) {
				andamento++;
			}
		}
		lblTotal.setText(String.valueOf(ordens.size()));
		lblAndamento.setText(String.valueOf(andamento));
		lblProntos.setText(String.valueOf(prontos));
	}

	// ---------- Ações ----------

	private void abrirOS() {
		int linha = tabelaOS.getSelectedRow();
		if (linha < 0) {
			return;
		}
		OrdemServico os = modeloOS.getOrdem(linha);
		if (os.getStatus() != Status.NAO_ABERTA) {
			Mensagens.aviso(this, "Esta ordem de serviço já foi aberta.");
			return;
		}
		DialogAbrirOS dialog = new DialogAbrirOS(SwingUtilities.getWindowAncestor(this), os);
		dialog.setVisible(true);
		if (dialog.isSalvo()) {
			carregar();
		}
	}

	private void excluirCadastro() {
		if (!Mensagens.confirmar(this,
				"Seu cadastro será excluído junto com seus equipamentos.\nDeseja continuar?")) {
			return;
		}

		final String cpf = cliente.getCpf();
		Mensagens.executarAcao(this, () -> {
			clienteDAO.excluir(cpf);
			return null;
		}, ok -> {
			Mensagens.sucesso(this, "Cadastro excluído.");
			tela.mostrarLogin();
		});
	}
}
