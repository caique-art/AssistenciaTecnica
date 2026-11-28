package front;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import login.Clientes;

/** Modelo da tabela que lista os clientes cadastrados. */
public class ModeloTabelaClientes extends AbstractTableModel {

	private static final String[] COLUNAS = { "Nome", "CPF", "Telefone" };

	private List<Clientes> clientes = new ArrayList<>();

	public void setClientes(List<Clientes> clientes) {
		this.clientes = clientes;
		fireTableDataChanged();
	}

	public Clientes getCliente(int linha) {
		return clientes.get(linha);
	}

	@Override
	public int getRowCount() {
		return clientes.size();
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
	public Object getValueAt(int linha, int coluna) {
		Clientes c = clientes.get(linha);
		switch (coluna) {
		case 0:
			return c.getNome();
		case 1:
			return c.getCpf();
		case 2:
			return c.getTelefone();
		default:
			return null;
		}
	}
}
