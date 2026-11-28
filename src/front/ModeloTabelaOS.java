package front;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import OrdemServico.OrdemServico;
import OrdemServico.Status;

/** Modelo da tabela que lista os equipamentos / ordens de serviço. */
public class ModeloTabelaOS extends AbstractTableModel {

	private static final String[] COLUNAS = { "Nº OS", "Produto", "Marca", "Modelo", "Serviço", "Defeito", "Status" };

	private List<OrdemServico> ordens = new ArrayList<>();

	public void setOrdens(List<OrdemServico> ordens) {
		this.ordens = ordens;
		fireTableDataChanged();
	}

	public List<OrdemServico> getOrdens() {
		return ordens;
	}

	public OrdemServico getOrdem(int linha) {
		return ordens.get(linha);
	}

	@Override
	public int getRowCount() {
		return ordens.size();
	}

	@Override
	public int getColumnCount() {
		return COLUNAS.length;
	}

	@Override
	public String getColumnName(int coluna) {
		return COLUNAS[coluna];
	}

	@Override
	public Class<?> getColumnClass(int coluna) {
		return coluna == 6 ? Status.class : Object.class;
	}

	@Override
	public Object getValueAt(int linha, int coluna) {
		OrdemServico os = ordens.get(linha);
		switch (coluna) {
		case 0:
			return os.getId();
		case 1:
			return os.getProduto();
		case 2:
			return os.getMarca();
		case 3:
			return os.getModelo();
		case 4:
			return os.getServico() == null ? "—" : os.getServico();
		case 5:
			return os.getDefeito() == null ? "—" : os.getDefeito();
		case 6:
			return os.getStatus();
		default:
			return null;
		}
	}
}
