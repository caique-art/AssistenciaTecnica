package front;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import login.Funcionario;

/** Modelo da tabela que lista os funcionários cadastrados. */
public class ModeloTabelaFuncionarios extends AbstractTableModel {

	private static final String[] COLUNAS = { "Nº", "Nome", "CPF", "Telefone", "E-mail" };

	private List<Funcionario> funcionarios = new ArrayList<>();

	public void setFuncionarios(List<Funcionario> funcionarios) {
		this.funcionarios = funcionarios;
		fireTableDataChanged();
	}

	public Funcionario getFuncionario(int linha) {
		return funcionarios.get(linha);
	}

	@Override
	public int getRowCount() {
		return funcionarios.size();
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
		Funcionario f = funcionarios.get(linha);
		switch (coluna) {
		case 0:
			return f.getNumeroFuncionario();
		case 1:
			return f.getNome();
		case 2:
			return f.getCpf();
		case 3:
			return f.getTelefone();
		case 4:
			return f.getEmail();
		default:
			return null;
		}
	}
}
