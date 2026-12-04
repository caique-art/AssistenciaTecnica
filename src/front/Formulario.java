package front;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Painel de formulário: cada campo aparece com o rótulo em cima,
 * um abaixo do outro (ou dois por linha).
 */
public class Formulario extends JPanel {

	private int linha = 0;

	public Formulario() {
		super(new GridBagLayout());
		setOpaque(false);
	}

	/** Adiciona um campo ocupando a linha inteira. */
	public void adicionar(String rotulo, JComponent campo) {
		adicionar(Estilo.rotulo(rotulo), campo);
	}

	/** Adiciona um campo com um rótulo já criado (permite alterar o texto do rótulo depois). */
	public void adicionar(JLabel rotulo, JComponent campo) {
		adicionarCelula(rotulo, campo, 0, 2);
		linha += 2;
	}

	/** Adiciona dois campos lado a lado na mesma linha. */
	public void adicionarDupla(String rotulo1, JComponent campo1, String rotulo2, JComponent campo2) {
		adicionarCelula(Estilo.rotulo(rotulo1), campo1, 0, 1);
		adicionarCelula(Estilo.rotulo(rotulo2), campo2, 1, 1);
		linha += 2;
	}

	/** Adiciona um texto de ajuda abaixo do último campo. */
	public void adicionarDica(String dica) {
		GridBagConstraints c = base(0, linha, 2);
		c.insets = new Insets(0, 0, 10, 0);
		JLabel label = Estilo.texto(dica);
		label.setFont(Estilo.SUBTITULO.deriveFont(12f));
		add(label, c);
		linha++;
	}

	private void adicionarCelula(JLabel rotulo, JComponent campo, int coluna, int largura) {
		GridBagConstraints cRotulo = base(coluna, linha, largura);
		cRotulo.insets = new Insets(0, coluna == 0 ? 0 : 6, 4, coluna == 0 && largura == 1 ? 6 : 0);
		add(rotulo, cRotulo);

		GridBagConstraints cCampo = base(coluna, linha + 1, largura);
		cCampo.insets = new Insets(0, coluna == 0 ? 0 : 6, 12, coluna == 0 && largura == 1 ? 6 : 0);
		add(campo, cCampo);
	}

	private GridBagConstraints base(int coluna, int linha, int largura) {
		GridBagConstraints c = new GridBagConstraints();
		c.gridx = coluna;
		c.gridy = linha;
		c.gridwidth = largura;
		c.weightx = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.anchor = GridBagConstraints.WEST;
		return c;
	}
}
