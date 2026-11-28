package front;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Cores, fontes e "fábricas" de componentes usados em todas as telas.
 * Centralizar aqui deixa o visual do sistema padronizado.
 */
public final class Estilo {

	// Paleta de cores
	public static final Color PRIMARIA = new Color(0x1E3A8A);
	public static final Color PRIMARIA_CLARA = new Color(0x2563EB);
	public static final Color FUNDO = new Color(0xF1F5F9);
	public static final Color CARTAO = Color.WHITE;
	public static final Color TEXTO = new Color(0x0F172A);
	public static final Color TEXTO_SECUNDARIO = new Color(0x64748B);
	public static final Color BORDA = new Color(0xE2E8F0);
	public static final Color SUCESSO = new Color(0x16A34A);
	public static final Color PERIGO = new Color(0xDC2626);
	public static final Color ALERTA = new Color(0xD97706);
	public static final Color SELECAO = new Color(0xDBEAFE);

	// Fontes
	public static final Font TITULO_GRANDE = new Font("Segoe UI", Font.BOLD, 28);
	public static final Font TITULO = new Font("Segoe UI", Font.BOLD, 20);
	public static final Font SUBTITULO = new Font("Segoe UI", Font.PLAIN, 13);
	public static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
	public static final Font NEGRITO = new Font("Segoe UI", Font.BOLD, 13);
	public static final Font SECAO = new Font("Segoe UI", Font.BOLD, 15);

	private Estilo() {
	}

	/** Usa o visual nativo do sistema operacional e traduz os botões padrão do Swing. */
	public static void aplicarLookAndFeel() {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception e) {
			// Se não conseguir, o Swing usa o visual padrão
		}
		UIManager.put("OptionPane.okButtonText", "OK");
		UIManager.put("OptionPane.cancelButtonText", "Cancelar");
		UIManager.put("OptionPane.yesButtonText", "Sim");
		UIManager.put("OptionPane.noButtonText", "Não");
		UIManager.put("OptionPane.messageFont", NORMAL);
		UIManager.put("OptionPane.buttonFont", NORMAL);
	}

	// ---------- Botões ----------

	public static JButton botao(String texto) {
		return new BotaoFlat(texto, PRIMARIA_CLARA, Color.WHITE);
	}

	public static JButton botaoPerigo(String texto) {
		return new BotaoFlat(texto, PERIGO, Color.WHITE);
	}

	public static JButton botaoSucesso(String texto) {
		return new BotaoFlat(texto, SUCESSO, Color.WHITE);
	}

	public static JButton botaoSecundario(String texto) {
		BotaoFlat botao = new BotaoFlat(texto, Color.WHITE, TEXTO);
		botao.setCorBorda(BORDA);
		return botao;
	}

	/** Botão claro usado sobre o cabeçalho azul. */
	public static JButton botaoCabecalho(String texto) {
		return new BotaoFlat(texto, new Color(255, 255, 255, 40), Color.WHITE);
	}

	// ---------- Campos ----------

	public static JTextField campoTexto() {
		JTextField campo = new JTextField(20);
		estilizarCampo(campo);
		return campo;
	}

	public static JPasswordField campoSenha() {
		JPasswordField campo = new JPasswordField(20);
		estilizarCampo(campo);
		return campo;
	}

	public static void estilizarCampo(JComponent campo) {
		campo.setFont(NORMAL);
		campo.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDA),
				BorderFactory.createEmptyBorder(7, 9, 7, 9)));
		campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 36));
	}

	// ---------- Textos ----------

	public static JLabel rotulo(String texto) {
		JLabel label = new JLabel(texto);
		label.setFont(NEGRITO);
		label.setForeground(TEXTO);
		return label;
	}

	public static JLabel texto(String texto) {
		JLabel label = new JLabel(texto);
		label.setFont(NORMAL);
		label.setForeground(TEXTO_SECUNDARIO);
		return label;
	}

	public static JLabel tituloSecao(String texto) {
		JLabel label = new JLabel(texto);
		label.setFont(SECAO);
		label.setForeground(TEXTO);
		return label;
	}

	// ---------- Painéis ----------

	/** Faixa azul no topo das telas, com título, subtítulo e botões à direita. */
	public static JPanel cabecalho(String titulo, String subtitulo, JComponent... acoes) {
		JPanel painel = new JPanel(new BorderLayout());
		painel.setBackground(PRIMARIA);
		painel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

		JPanel textos = new JPanel();
		textos.setOpaque(false);
		textos.setLayout(new javax.swing.BoxLayout(textos, javax.swing.BoxLayout.Y_AXIS));

		JLabel lblTitulo = new JLabel(titulo);
		lblTitulo.setFont(TITULO);
		lblTitulo.setForeground(Color.WHITE);

		JLabel lblSubtitulo = new JLabel(subtitulo);
		lblSubtitulo.setFont(SUBTITULO);
		lblSubtitulo.setForeground(new Color(0xBFDBFE));

		textos.add(lblTitulo);
		textos.add(lblSubtitulo);
		painel.add(textos, BorderLayout.WEST);

		JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		botoes.setOpaque(false);
		for (JComponent acao : acoes) {
			botoes.add(acao);
		}
		painel.add(botoes, BorderLayout.EAST);
		return painel;
	}

	/** Painel branco com borda fina, usado para agrupar conteúdo. */
	public static JPanel cartao(java.awt.LayoutManager layout) {
		JPanel painel = new JPanel(layout);
		painel.setBackground(CARTAO);
		painel.setBorder(bordaCartao());
		return painel;
	}

	public static Border bordaCartao() {
		return BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(BORDA),
				BorderFactory.createEmptyBorder(16, 16, 16, 16));
	}

	/** Linha de botões alinhados à esquerda, sem fundo. */
	public static JPanel linhaBotoes(int alinhamento, Component... componentes) {
		JPanel painel = new JPanel(new FlowLayout(alinhamento, 8, 0));
		painel.setOpaque(false);
		for (Component c : componentes) {
			painel.add(c);
		}
		return painel;
	}

	// ---------- Tabelas ----------

	public static void estilizarTabela(JTable tabela) {
		tabela.setFont(NORMAL);
		tabela.setRowHeight(32);
		tabela.setShowVerticalLines(false);
		tabela.setGridColor(BORDA);
		tabela.setSelectionBackground(SELECAO);
		tabela.setSelectionForeground(TEXTO);
		tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		tabela.setFillsViewportHeight(true);
		tabela.setAutoCreateRowSorter(false);

		JTableHeader header = tabela.getTableHeader();
		header.setFont(NEGRITO);
		header.setReorderingAllowed(false);
		header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));

		// Renderizador padrão das células, com um respiro nas laterais
		tabela.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionado,
					boolean foco, int linha, int coluna) {
				super.getTableCellRendererComponent(t, valor, selecionado, false, linha, coluna);
				setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
				return this;
			}
		});
	}

	public static JScrollPane rolagem(JComponent componente) {
		JScrollPane scroll = new JScrollPane(componente);
		scroll.setBorder(BorderFactory.createLineBorder(BORDA));
		scroll.getViewport().setBackground(CARTAO);
		return scroll;
	}
}
