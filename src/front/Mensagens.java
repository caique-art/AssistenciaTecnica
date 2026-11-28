package front;

import java.awt.Component;

import javax.swing.JOptionPane;

/** Janelas de mensagem padronizadas (erro, aviso, sucesso e confirmação). */
public final class Mensagens {

	private Mensagens() {
	}

	public static void erro(Component pai, String mensagem) {
		JOptionPane.showMessageDialog(pai, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
	}

	public static void aviso(Component pai, String mensagem) {
		JOptionPane.showMessageDialog(pai, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
	}

	public static void sucesso(Component pai, String mensagem) {
		JOptionPane.showMessageDialog(pai, mensagem, "Sucesso", JOptionPane.INFORMATION_MESSAGE);
	}

	public static boolean confirmar(Component pai, String mensagem) {
		Object[] opcoes = { "Sim", "Não" };
		int resposta = JOptionPane.showOptionDialog(pai, mensagem, "Confirmação",
				JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[1]);
		return resposta == 0;
	}

	/**
	 * Executa uma ação que acessa o banco. Se o DAO lançar um erro,
	 * mostra a mensagem em vez de travar a tela.
	 */
	public static void executar(Component pai, Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException e) {
			erro(pai, e.getMessage());
		}
	}
}
