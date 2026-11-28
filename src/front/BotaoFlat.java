package front;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

/**
 * Botão "flat" com cantos arredondados, que muda de tom ao passar o mouse.
 * Desenhado manualmente para ter o mesmo visual em qualquer sistema.
 */
public class BotaoFlat extends JButton {

	private final Color corFundo;
	private Color corBorda;

	public BotaoFlat(String texto, Color corFundo, Color corTexto) {
		super(texto);
		this.corFundo = corFundo;

		setFont(Estilo.NEGRITO);
		setForeground(corTexto);
		setContentAreaFilled(false);
		setFocusPainted(false);
		setBorderPainted(false);
		setOpaque(false);
		setRolloverEnabled(true);
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
	}

	public void setCorBorda(Color corBorda) {
		this.corBorda = corBorda;
	}

	@Override
	public Dimension getPreferredSize() {
		Dimension d = super.getPreferredSize();
		return new Dimension(d.width, Math.max(d.height, 36));
	}

	@Override
	protected void paintComponent(Graphics g) {
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		Color cor = corFundo;
		if (!isEnabled()) {
			cor = new Color(0xCBD5E1);
		} else if (getModel().isPressed()) {
			cor = escurecer(corFundo, 0.80f);
		} else if (getModel().isRollover()) {
			cor = escurecer(corFundo, 0.90f);
		}

		g2.setColor(cor);
		g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);

		if (corBorda != null) {
			g2.setColor(corBorda);
			g2.setStroke(new BasicStroke(1f));
			g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
		}
		g2.dispose();

		super.paintComponent(g);
	}

	private static Color escurecer(Color cor, float fator) {
		return new Color(
				Math.round(cor.getRed() * fator),
				Math.round(cor.getGreen() * fator),
				Math.round(cor.getBlue() * fator),
				Math.max(cor.getAlpha(), 60));
	}
}
