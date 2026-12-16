package front;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import OrdemServico.OrdemServico;
import OrdemServico.Status;
import ordemServicoDao.OrdemServicoDAO;
import util.Validacao;

/**
 * Abre a ordem de serviço de um equipamento, escolhendo o tipo de serviço
 * (mesmas regras do menu de console: Limpeza, Manutenção Preventiva ou Defeito).
 */
public class DialogAbrirOS extends DialogBase {

	private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();
	private final OrdemServico ordem;

	private final JRadioButton opLimpeza = new JRadioButton("Limpeza");
	private final JRadioButton opManutencao = new JRadioButton("Manutenção preventiva");
	private final JRadioButton opConserto = new JRadioButton("Conserto (aparelho com defeito)");
	private final JTextArea campoDefeito = new JTextArea(4, 30);
	private final JLabel lblDefeito = Estilo.rotulo("Defeito relatado");

	private boolean salvo = false;

	public DialogAbrirOS(Window dono, OrdemServico ordem) {
		super(dono, "Abrir ordem de serviço",
				"OS nº " + ordem.getId() + "  •  " + ordem.getProduto() + " " + texto(ordem.getMarca()) + " "
						+ texto(ordem.getModelo()));
		this.ordem = ordem;

		ButtonGroup grupo = new ButtonGroup();
		JPanel opcoes = new JPanel(new GridLayout(0, 1, 0, 4));
		opcoes.setOpaque(false);
		for (JRadioButton op : new JRadioButton[] { opLimpeza, opManutencao, opConserto }) {
			op.setFont(Estilo.NORMAL);
			op.setOpaque(false);
			op.addActionListener(e -> atualizarCampoDefeito());
			grupo.add(op);
			opcoes.add(op);
		}

		campoDefeito.setFont(Estilo.NORMAL);
		campoDefeito.setLineWrap(true);
		campoDefeito.setWrapStyleWord(true);
		campoDefeito.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
		JScrollPane rolagemDefeito = Estilo.rolagem(campoDefeito);
		rolagemDefeito.setPreferredSize(new Dimension(380, 90));

		JPanel painelDefeito = new JPanel(new BorderLayout(0, 4));
		painelDefeito.setOpaque(false);
		painelDefeito.add(lblDefeito, BorderLayout.NORTH);
		painelDefeito.add(rolagemDefeito, BorderLayout.CENTER);

		JPanel conteudo = new JPanel(new BorderLayout(0, 16));
		conteudo.setOpaque(false);
		JPanel topo = new JPanel(new BorderLayout(0, 6));
		topo.setOpaque(false);
		topo.add(Estilo.rotulo("Tipo de serviço"), BorderLayout.NORTH);
		topo.add(opcoes, BorderLayout.CENTER);
		conteudo.add(topo, BorderLayout.NORTH);
		conteudo.add(painelDefeito, BorderLayout.CENTER);

		preencherComDadosAtuais();
		atualizarCampoDefeito();

		JButton salvar = Estilo.botaoSucesso("Abrir OS");
		JButton cancelar = Estilo.botaoSecundario("Cancelar");
		salvar.addActionListener(e -> salvar());
		cancelar.addActionListener(e -> dispose());

		montar(conteudo, salvar, cancelar);
	}

	public boolean isSalvo() {
		return salvo;
	}

	private void preencherComDadosAtuais() {
		String servico = ordem.getServico();
		if ("Manutenção Preventiva".equals(servico)) {
			opManutencao.setSelected(true);
		} else if ("Defeito".equals(servico)) {
			opConserto.setSelected(true);
			campoDefeito.setText(ordem.getDefeito() == null ? "" : ordem.getDefeito());
		} else {
			opLimpeza.setSelected(true);
		}
	}

	private void atualizarCampoDefeito() {
		boolean habilitado = !opLimpeza.isSelected();
		campoDefeito.setEnabled(habilitado);
		campoDefeito.setBackground(habilitado ? Estilo.CARTAO : Estilo.FUNDO);
		lblDefeito.setText(opConserto.isSelected() ? "Defeito relatado *"
				: opManutencao.isSelected() ? "O aparelho apresenta algum defeito? (opcional)"
						: "Defeito relatado (não se aplica à limpeza)");
	}

	private void salvar() {
		if (ordem.getStatus() != Status.NAO_ABERTA) {
			Mensagens.aviso(this, "Esta ordem de serviço já foi aberta.");
			dispose();
			return;
		}

		String defeito = campoDefeito.getText().trim();
		if (Validacao.excede(defeito, Validacao.MAX_DEFEITO)) {
			Mensagens.aviso(this, "O defeito deve ter no máximo " + Validacao.MAX_DEFEITO + " caracteres.");
			return;
		}

		final String novoServico;
		final String novoDefeito;

		if (opLimpeza.isSelected()) {
			novoServico = "Limpeza";
			novoDefeito = null;
		} else if (opManutencao.isSelected() && defeito.isEmpty()) {
			novoServico = "Manutenção Preventiva";
			novoDefeito = null;
		} else {
			// Conserto, ou manutenção em que foi informado um defeito
			if (defeito.isEmpty()) {
				Mensagens.aviso(this, "Descreva o defeito do aparelho.");
				return;
			}
			novoServico = "Defeito";
			novoDefeito = defeito;
		}

		final String servicoAnterior = ordem.getServico();
		final String defeitoAnterior = ordem.getDefeito();
		final Status statusAnterior = ordem.getStatus();

		ordem.setServico(novoServico);
		ordem.setDefeito(novoDefeito);
		ordem.setStatus(Status.ABERTA);

		Mensagens.executarAcao(this, () -> {
			ordemServicoDAO.atualizar(ordem);
			return null;
		}, ok -> {
			salvo = true;
			Mensagens.sucesso(this, "Ordem de serviço aberta com sucesso.");
			dispose();
		}, () -> {
			ordem.setServico(servicoAnterior);
			ordem.setDefeito(defeitoAnterior);
			ordem.setStatus(statusAnterior);
		});
	}

	private static String texto(String valor) {
		return valor == null ? "" : valor;
	}
}
