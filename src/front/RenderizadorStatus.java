package front;

import java.awt.Color;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;

import OrdemServico.Status;

/** Mostra o status da OS em negrito e com uma cor para cada situação. */
public class RenderizadorStatus extends DefaultTableCellRenderer {

	@Override
	public Component getTableCellRendererComponent(JTable tabela, Object valor, boolean selecionado,
			boolean foco, int linha, int coluna) {
		super.getTableCellRendererComponent(tabela, valor, selecionado, false, linha, coluna);
		setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
		setFont(Estilo.NEGRITO);

		if (valor instanceof Status status) {
			setText("● " + status.toString());
			setForeground(cor(status));
		}
		return this;
	}

	public static Color cor(Status status) {
		switch (status) {
		case NAO_ABERTA:
			return Estilo.TEXTO_SECUNDARIO;
		case ABERTA:
			return Estilo.PRIMARIA_CLARA;
		case EM_MANUTENCAO:
			return Estilo.ALERTA;
		case FINALIZANDO:
			return new Color(0x7C3AED);
		case PRONTO_PARA_RETIRADA:
			return Estilo.SUCESSO;
		default:
			return Estilo.TEXTO;
		}
	}
}
