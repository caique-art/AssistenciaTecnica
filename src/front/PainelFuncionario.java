package front;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.regex.Pattern;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

import OrdemServico.OrdemServico;
import OrdemServico.Status;
import login.Clientes;
import login.Funcionario;
import clienteDao.ClienteDAO;
import ordemServicoDao.OrdemServicoDAO;

/**
 * Painel do funcionário: lista de clientes à esquerda e, à direita,
 * os dados e os equipamentos/OS do cliente selecionado.
 */
public class PainelFuncionario extends JPanel {

	private final ClienteDAO clienteDAO = new ClienteDAO();
	private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();

	// Lista de clientes
	private final ModeloTabelaClientes modeloClientes = new ModeloTabelaClientes();
	private final JTable tabelaClientes = new JTable(modeloClientes);
	private final TableRowSorter<ModeloTabelaClientes> filtroClientes = new TableRowSorter<>(modeloClientes);
	private final JTextField campoBusca = Estilo.campoTexto();
	private final JLabel lblTotalClientes = Estilo.texto(" ");

	// Cliente selecionado
	private Clientes clienteSelecionado;
	private final JLabel lblNome = new JLabel("Selecione um cliente");
	private final JLabel lblCpf = Estilo.texto(" ");
	private final JLabel lblTelefone = Estilo.texto(" ");
	private final JLabel lblEmail = Estilo.texto(" ");

	// Equipamentos / OS
	private final ModeloTabelaOS modeloOS = new ModeloTabelaOS();
	private final JTable tabelaOS = new JTable(modeloOS);

	private final JButton btnExcluirCliente = Estilo.botaoPerigo("Excluir cliente");
	private final JButton btnNovoEquipamento = Estilo.botao("+ Equipamento");
	private final JButton btnAbrirOS = Estilo.botaoSucesso("Abrir OS");
	private final JButton btnStatus = Estilo.botaoSecundario("Alterar status");
	private final JButton btnExcluirEquipamento = Estilo.botaoSecundario("Excluir equipamento");

	public PainelFuncionario(TelaPrincipal tela, Funcionario funcionario) {
		super(new BorderLayout());
		setBackground(Estilo.FUNDO);

		JButton btnNovoCliente = Estilo.botaoCabecalho("+ Novo cliente");
		JButton btnNovoFuncionario = Estilo.botaoCabecalho("+ Novo funcionário");
		JButton btnFuncionarios = Estilo.botaoCabecalho("Funcionários");
		JButton btnSair = Estilo.botaoCabecalho("Sair");
		btnNovoCliente.addActionListener(e -> novoCliente());
		btnNovoFuncionario.addActionListener(e -> new DialogCadastroFuncionario(janela()).setVisible(true));
		btnFuncionarios.addActionListener(e -> new DialogGerenciarFuncionarios(janela(), funcionario).setVisible(true));
		btnSair.addActionListener(e -> tela.mostrarLogin());

		add(Estilo.cabecalho("Painel do Funcionário",
				"Olá, " + funcionario.getNome() + "  •  Funcionário nº " + funcionario.getNumeroFuncionario(),
				btnNovoCliente, btnNovoFuncionario, btnFuncionarios, btnSair), BorderLayout.NORTH);

		JSplitPane divisao = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, criarListaClientes(), criarDetalhesCliente());
		divisao.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
		divisao.setDividerLocation(340);
		divisao.setDividerSize(12);
		divisao.setOpaque(false);
		divisao.setContinuousLayout(true);
		add(divisao, BorderLayout.CENTER);

		configurarEventos();
		atualizarBotoes();
	}

	// ---------- Montagem da tela ----------

	private JComponent criarListaClientes() {
		JPanel cartao = Estilo.cartao(new BorderLayout(0, 12));

		JPanel topo = new JPanel(new BorderLayout(0, 8));
		topo.setOpaque(false);
		JPanel titulo = new JPanel(new BorderLayout());
		titulo.setOpaque(false);
		titulo.add(Estilo.tituloSecao("Clientes"), BorderLayout.WEST);
		titulo.add(lblTotalClientes, BorderLayout.EAST);
		topo.add(titulo, BorderLayout.NORTH);
		campoBusca.setToolTipText("Buscar por nome ou CPF");
		topo.add(campoBusca, BorderLayout.CENTER);
		topo.add(Estilo.texto("Digite para filtrar por nome ou CPF"), BorderLayout.SOUTH);
		cartao.add(topo, BorderLayout.NORTH);

		Estilo.estilizarTabela(tabelaClientes);
		tabelaClientes.setRowSorter(filtroClientes);
		cartao.add(Estilo.rolagem(tabelaClientes), BorderLayout.CENTER);

		cartao.add(Estilo.linhaBotoes(FlowLayout.RIGHT, btnExcluirCliente), BorderLayout.SOUTH);
		return cartao;
	}

	private JComponent criarDetalhesCliente() {
		JPanel cartao = Estilo.cartao(new BorderLayout(0, 16));

		// Dados do cliente
		JPanel dados = new JPanel(new BorderLayout(0, 6));
		dados.setOpaque(false);
		lblNome.setFont(Estilo.TITULO);
		lblNome.setForeground(Estilo.TEXTO);
		dados.add(lblNome, BorderLayout.NORTH);
		JPanel linhaDados = new JPanel(new GridLayout(1, 3, 16, 0));
		linhaDados.setOpaque(false);
		linhaDados.add(lblCpf);
		linhaDados.add(lblTelefone);
		linhaDados.add(lblEmail);
		dados.add(linhaDados, BorderLayout.CENTER);
		dados.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDA),
				BorderFactory.createEmptyBorder(0, 0, 14, 0)));
		cartao.add(dados, BorderLayout.NORTH);

		// Tabela de equipamentos
		JPanel centro = new JPanel(new BorderLayout(0, 10));
		centro.setOpaque(false);
		JPanel tituloOS = new JPanel(new BorderLayout());
		tituloOS.setOpaque(false);
		tituloOS.add(Estilo.tituloSecao("Equipamentos e ordens de serviço"), BorderLayout.WEST);
		tituloOS.add(Estilo.linhaBotoes(FlowLayout.RIGHT, btnNovoEquipamento), BorderLayout.EAST);
		centro.add(tituloOS, BorderLayout.NORTH);

		Estilo.estilizarTabela(tabelaOS);
		tabelaOS.setDefaultRenderer(Status.class, new RenderizadorStatus());
		tabelaOS.getColumnModel().getColumn(0).setMaxWidth(70);
		tabelaOS.getColumnModel().getColumn(6).setPreferredWidth(190);
		centro.add(Estilo.rolagem(tabelaOS), BorderLayout.CENTER);
		cartao.add(centro, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new BorderLayout(12, 0));
		rodape.setOpaque(false);
		rodape.add(Estilo.texto("Selecione um equipamento para gerenciar."), BorderLayout.CENTER);
		rodape.add(Estilo.linhaBotoes(FlowLayout.RIGHT, btnExcluirEquipamento, btnStatus, btnAbrirOS), BorderLayout.EAST);
		cartao.add(rodape, BorderLayout.SOUTH);

		return cartao;
	}

	private void configurarEventos() {
		campoBusca.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) {
				filtrar();
			}

			@Override
			public void removeUpdate(DocumentEvent e) {
				filtrar();
			}

			@Override
			public void changedUpdate(DocumentEvent e) {
				filtrar();
			}
		});

		tabelaClientes.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				selecionarCliente();
			}
		});
		tabelaOS.getSelectionModel().addListSelectionListener(e -> atualizarBotoes());

		btnExcluirCliente.addActionListener(e -> excluirCliente());
		btnNovoEquipamento.addActionListener(e -> novoEquipamento());
		btnAbrirOS.addActionListener(e -> abrirOS());
		btnStatus.addActionListener(e -> alterarStatus());
		btnExcluirEquipamento.addActionListener(e -> excluirEquipamento());
	}

	// ---------- Carregamento de dados ----------

	/** Busca todos os clientes no banco e preenche a lista da esquerda. */
	public void carregarClientes() {
		final String cpfSelecionado = clienteSelecionado == null ? null : clienteSelecionado.getCpf();

		Mensagens.executarConsulta(this, clienteDAO::listar, clientes -> {
			modeloClientes.setClientes(clientes);
			lblTotalClientes.setText(modeloClientes.getRowCount() + " cadastrado(s)");

			// Mantém selecionado o mesmo cliente de antes, se ele ainda existir
			if (cpfSelecionado != null) {
				for (int i = 0; i < modeloClientes.getRowCount(); i++) {
					if (cpfSelecionado.equals(modeloClientes.getCliente(i).getCpf())) {
						int linhaVisivel = tabelaClientes.convertRowIndexToView(i);
						if (linhaVisivel >= 0) {
							tabelaClientes.setRowSelectionInterval(linhaVisivel, linhaVisivel);
						}
						return;
					}
				}
			}
			selecionarCliente();
		});
	}

	private void carregarOrdens() {
		modeloOS.setOrdens(new java.util.ArrayList<>());
		atualizarBotoes();
		if (clienteSelecionado != null) {
			final String cpf = clienteSelecionado.getCpf();
			Mensagens.executarConsulta(this, () -> ordemServicoDAO.listarPorCpf(cpf), ordens -> {
				if (clienteSelecionado != null && cpf.equals(clienteSelecionado.getCpf())) {
					modeloOS.setOrdens(ordens);
					atualizarBotoes();
				}
			});
		}
	}

	private void filtrar() {
		String texto = campoBusca.getText().trim();
		filtroClientes.setRowFilter(texto.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 0, 1));
	}

	private void selecionarCliente() {
		int linha = tabelaClientes.getSelectedRow();
		clienteSelecionado = linha < 0 ? null : modeloClientes.getCliente(tabelaClientes.convertRowIndexToModel(linha));

		if (clienteSelecionado == null) {
			lblNome.setText("Selecione um cliente");
			lblCpf.setText("Escolha um cliente na lista ao lado para ver os equipamentos.");
			lblTelefone.setText(" ");
			lblEmail.setText(" ");
		} else {
			lblNome.setText(clienteSelecionado.getNome());
			lblCpf.setText("CPF: " + clienteSelecionado.getCpf());
			lblTelefone.setText("Telefone: " + valor(clienteSelecionado.getTelefone()));
			lblEmail.setText("E-mail: " + valor(clienteSelecionado.getEmail()));
		}
		carregarOrdens();
	}

	private void atualizarBotoes() {
		boolean temCliente = clienteSelecionado != null;
		OrdemServico os = ordemSelecionada();

		btnExcluirCliente.setEnabled(temCliente);
		btnNovoEquipamento.setEnabled(temCliente);
		btnAbrirOS.setEnabled(os != null && os.getStatus() == Status.NAO_ABERTA);
		btnStatus.setEnabled(os != null && os.getStatus() != Status.NAO_ABERTA);
		btnExcluirEquipamento.setEnabled(os != null);
	}

	private OrdemServico ordemSelecionada() {
		int linha = tabelaOS.getSelectedRow();
		return linha < 0 ? null : modeloOS.getOrdem(linha);
	}

	// ---------- Ações ----------

	private void novoCliente() {
		DialogCadastroCliente dialog = new DialogCadastroCliente(janela());
		dialog.setVisible(true);
		if (dialog.isSalvo()) {
			carregarClientes();
		}
	}

	private void novoEquipamento() {
		DialogCadastroEquipamento dialog = new DialogCadastroEquipamento(janela(), clienteSelecionado);
		dialog.setVisible(true);
		if (dialog.getQuantidadeSalva() > 0) {
			carregarOrdens();
		}
	}

	private void abrirOS() {
		OrdemServico os = ordemSelecionada();
		if (os == null) {
			return;
		}
		if (os.getStatus() != Status.NAO_ABERTA) {
			Mensagens.aviso(this, "Esta ordem de serviço já foi aberta. Use \"Alterar status\".");
			return;
		}
		DialogAbrirOS dialog = new DialogAbrirOS(janela(), os);
		dialog.setVisible(true);
		if (dialog.isSalvo()) {
			carregarOrdens();
		}
	}

	private void alterarStatus() {
		OrdemServico os = ordemSelecionada();
		if (os == null) {
			return;
		}
		if (os.getStatus() == Status.NAO_ABERTA) {
			Mensagens.aviso(this, "Essa ordem de serviço ainda não foi aberta.");
			return;
		}

		Status[] opcoes = { Status.ABERTA, Status.EM_MANUTENCAO, Status.FINALIZANDO, Status.PRONTO_PARA_RETIRADA };
		Status novo = (Status) JOptionPane.showInputDialog(this,
				"Novo status da OS nº " + os.getId() + " (" + os.getProduto() + "):",
				"Alterar status", JOptionPane.QUESTION_MESSAGE, null, opcoes, os.getStatus());

		if (novo != null && novo != os.getStatus()) {
			final Status anterior = os.getStatus();
			os.setStatus(novo);
			Mensagens.executarAcao(this, () -> {
				ordemServicoDAO.atualizar(os);
				return null;
			}, ok -> {
				Mensagens.sucesso(this, "Status atualizado com sucesso.");
				carregarOrdens();
			}, () -> {
				os.setStatus(anterior);
				tabelaOS.repaint();
				atualizarBotoes();
			});
		}
	}

	private void excluirEquipamento() {
		OrdemServico os = ordemSelecionada();
		if (os == null) {
			return;
		}
		if (Mensagens.confirmar(this, "Excluir o equipamento \"" + os.getProduto() + "\" (OS nº " + os.getId() + ")?")) {
			final int id = os.getId();
			Mensagens.executarAcao(this, () -> {
				ordemServicoDAO.excluir(id);
				return null;
			}, ok -> carregarOrdens());
		}
	}

	private void excluirCliente() {
		Clientes cliente = clienteSelecionado;
		if (cliente == null) {
			return;
		}
		if (Mensagens.confirmar(this, "Excluir o cadastro de " + cliente.getNome()
				+ "?\nTodos os equipamentos e ordens de serviço dele também serão apagados.")) {
			final String cpf = cliente.getCpf();
			Mensagens.executarAcao(this, () -> {
				clienteDAO.excluir(cpf);
				return null;
			}, ok -> {
				Mensagens.sucesso(this, "Cadastro excluído.");
				tabelaClientes.clearSelection();
				carregarClientes();
			});
		}
	}

	private Window janela() {
		return SwingUtilities.getWindowAncestor(this);
	}

	private static String valor(String texto) {
		return texto == null || texto.isBlank() ? "Não informado" : texto;
	}
}
