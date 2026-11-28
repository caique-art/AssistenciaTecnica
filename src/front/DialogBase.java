package front;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

/**
 * Base para as janelas de cadastro/edição: cabeçalho azul, conteúdo no meio
 * e botões no rodapé. ESC fecha a janela.
 */
public abstract class DialogBase extends JDialog {

	private final String titulo;
	private final String subtitulo;

	protected DialogBase(Window dono, String titulo, String subtitulo) {
		super(dono, titulo, ModalityType.APPLICATION_MODAL);
		this.titulo = titulo;
		this.subtitulo = subtitulo;
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setResizable(false);

		getRootPane().registerKeyboardAction(e -> dispose(),
				KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
	}

	/** Monta a janela. O primeiro botão vira o botão padrão (acionado com Enter). */
	protected void montar(JComponent conteudo, JButton... botoes) {
		JPanel raiz = new JPanel(new BorderLayout());
		raiz.setBackground(Estilo.CARTAO);

		raiz.add(Estilo.cabecalho(titulo, subtitulo), BorderLayout.NORTH);

		conteudo.setBorder(BorderFactory.createEmptyBorder(20, 24, 8, 24));
		raiz.add(conteudo, BorderLayout.CENTER);

		JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
		rodape.setBackground(Estilo.FUNDO);
		rodape.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.BORDA),
				BorderFactory.createEmptyBorder(12, 16, 12, 16)));
		// Exibe da direita para a esquerda: o botão principal fica na ponta
		for (int i = botoes.length - 1; i >= 0; i--) {
			rodape.add(botoes[i]);
		}
		raiz.add(rodape, BorderLayout.SOUTH);

		if (botoes.length > 0) {
			getRootPane().setDefaultButton(botoes[0]);
		}

		setContentPane(raiz);
		pack();
		setMinimumSize(getSize());
		setLocationRelativeTo(getOwner());
	}
}
