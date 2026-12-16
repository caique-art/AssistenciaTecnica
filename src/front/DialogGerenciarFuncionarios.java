package front;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Window;
import java.util.regex.Pattern;

import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;

import funcionarioDao.FuncionarioDAO;
import login.Funcionario;

/**
 * Janela de consulta e exclusão de funcionários.
 * Exige a senha de acesso da assistência e impede excluir o funcionário logado.
 */
public class DialogGerenciarFuncionarios extends DialogBase {

	private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
	private final Funcionario funcionarioLogado;

	private final ModeloTabelaFuncionarios modelo = new ModeloTabelaFuncionarios();
	private final JTable tabela = new JTable(modelo);
	private final TableRowSorter<ModeloTabelaFuncionarios> filtro = new TableRowSorter<>(modelo);

	private final JTextField campoBusca = Estilo.campoTexto();
	private final JLabel lblTotal = Estilo.texto(" ");
	private final JLabel lblAviso = Estilo.texto("Selecione um funcionário para excluir.");

	private final JButton btnExcluir = Estilo.botaoPerigo("Excluir funcionário");
	private final JButton btnFechar = Estilo.botaoSecundario("Fechar");

	public DialogGerenciarFuncionarios(Window dono, Funcionario funcionarioLogado) {
		super(dono, "Gerenciar funcionários", "Consulte ou exclua funcionários cadastrados");
		this.funcionarioLogado = funcionarioLogado;

		JPanel topo = new JPanel(new BorderLayout(0, 8));
		topo.setOpaque(false);
		JPanel titulo = new JPanel(new BorderLayout());
		titulo.setOpaque(false);
		titulo.add(Estilo.tituloSecao("Funcionários"), BorderLayout.WEST);
		titulo.add(lblTotal, BorderLayout.EAST);
		topo.add(titulo, BorderLayout.NORTH);
		campoBusca.setToolTipText("Buscar por número, nome ou CPF");
		topo.add(campoBusca, BorderLayout.CENTER);
		topo.add(Estilo.texto("Digite para filtrar por nº, nome ou CPF"), BorderLayout.SOUTH);

		Estilo.estilizarTabela(tabela);
		tabela.setRowSorter(filtro);
		tabela.getColumnModel().getColumn(0).setMaxWidth(65);
		JScrollPane rolagem = Estilo.rolagem(tabela);
		rolagem.setPreferredSize(new Dimension(660, 260));

		JPanel conteudo = new JPanel(new BorderLayout(0, 10));
		conteudo.setOpaque(false);
		conteudo.add(topo, BorderLayout.NORTH);
		conteudo.add(rolagem, BorderLayout.CENTER);
		conteudo.add(lblAviso, BorderLayout.SOUTH);

		configurarEventos();
		carregarFuncionarios();
		montar(conteudo, btnFechar, btnExcluir);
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

		tabela.getSelectionModel().addListSelectionListener(e -> {
			if (!e.getValueIsAdjusting()) {
				atualizarBotaoExcluir();
			}
		});

		btnExcluir.addActionListener(e -> excluirSelecionado());
		btnFechar.addActionListener(e -> dispose());
	}

	private void carregarFuncionarios() {
		Mensagens.executarConsulta(this, funcionarioDAO::listarTodos, lista -> {
			modelo.setFuncionarios(lista);
			lblTotal.setText(modelo.getRowCount() + " cadastrado(s)");
			atualizarBotaoExcluir();
		});
	}

	private void filtrar() {
		String texto = campoBusca.getText().trim();
		filtro.setRowFilter(texto.isEmpty() ? null : RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 0, 1, 2));
	}

	private Funcionario funcionarioSelecionado() {
		int linha = tabela.getSelectedRow();
		return linha < 0 ? null : modelo.getFuncionario(tabela.convertRowIndexToModel(linha));
	}

	private void atualizarBotaoExcluir() {
		Funcionario selecionado = funcionarioSelecionado();
		if (selecionado == null) {
			btnExcluir.setEnabled(false);
			lblAviso.setText("Selecione um funcionário para excluir.");
		} else if (selecionado.getCpf().equals(funcionarioLogado.getCpf())) {
			btnExcluir.setEnabled(false);
			lblAviso.setText("Você não pode excluir o próprio cadastro enquanto está logado.");
		} else {
			btnExcluir.setEnabled(true);
			lblAviso.setText("Exigirá a senha de acesso da assistência para confirmar.");
		}
	}

	private void excluirSelecionado() {
		Funcionario selecionado = funcionarioSelecionado();
		if (selecionado == null || selecionado.getCpf().equals(funcionarioLogado.getCpf())) {
			return;
		}

		JPasswordField campoSenha = Estilo.campoSenha();
		JPanel painel = new JPanel();
		painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
		painel.add(new JLabel("Informe a senha de acesso da assistência:"));
		painel.add(campoSenha);

		int resposta = JOptionPane.showConfirmDialog(this, painel, "Autorização", JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.QUESTION_MESSAGE);
		if (resposta != JOptionPane.OK_OPTION) {
			return;
		}

		if (!DialogCadastroFuncionario.SENHA_ACESSO.equals(new String(campoSenha.getPassword()))) {
			Mensagens.erro(this, "Senha de acesso incorreta!");
			return;
		}

		if (!Mensagens.confirmar(this, "Excluir o funcionário " + selecionado.getNome() + " (nº "
				+ selecionado.getNumeroFuncionario() + ")?")) {
			return;
		}

		final String cpf = selecionado.getCpf();
		Mensagens.executarAcao(this, () -> {
			funcionarioDAO.excluir(cpf);
			return null;
		}, ok -> {
			Mensagens.sucesso(this, "Funcionário excluído com sucesso.");
			carregarFuncionarios();
		});
	}
}
