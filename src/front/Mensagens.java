package front;

import java.awt.Component;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseMotionAdapter;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/** Janelas de mensagem padronizadas e execução assíncrona fora da EDT. */
public final class Mensagens {

	private static final String PROP_OCUPADO = "assistencia.ocupado";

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
	 * Extrai a primeira mensagem não vazia da cadeia de causas.
	 * Garante um texto legível mesmo quando a exceção não traz mensagem.
	 */
	public static String mensagemDe(Throwable e) {
		if (e == null) {
			return "Ocorreu um erro inesperado.";
		}
		Throwable atual = e;
		while (atual != null) {
			String msg = atual.getMessage();
			if (msg != null && !msg.isBlank()) {
				return msg;
			}
			atual = atual.getCause();
		}
		return "Ocorreu um erro inesperado (" + e.getClass().getSimpleName() + ").";
	}

	/**
	 * Executa uma ação que acessa o banco. Se o DAO lançar um erro,
	 * mostra a mensagem em vez de travar a tela.
	 */
	public static void executar(Component pai, Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException e) {
			erro(pai, mensagemDe(e));
		}
	}

	/** Executa uma consulta em background (sem bloquear a janela) e entrega o resultado na EDT. */
	public static <T> void executarConsulta(Component pai, Callable<T> tarefa, Consumer<T> aoConcluir) {
		new SwingWorker<T, Void>() {
			@Override
			protected T doInBackground() throws Exception {
				return tarefa.call();
			}

			@Override
			protected void done() {
				try {
					T resultado = get();
					if (aoConcluir != null) {
						aoConcluir.accept(resultado);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				} catch (ExecutionException e) {
					erro(pai, mensagemDe(e.getCause()));
				} catch (RuntimeException e) {
					erro(pai, mensagemDe(e));
				}
			}
		}.execute();
	}

	/** Executa uma ação em background bloqueando a janela contra duplo envio. */
	public static <T> void executarAcao(Component pai, Callable<T> tarefa, Consumer<T> aoConcluir) {
		executarAcao(pai, tarefa, aoConcluir, null);
	}

	/** Executa uma ação em background bloqueando a janela, com callback opcional em caso de falha. */
	public static <T> void executarAcao(Component pai, Callable<T> tarefa, Consumer<T> aoConcluir, Runnable aoFalhar) {
		JRootPane raiz = pai == null ? null : SwingUtilities.getRootPane(pai);
		if (raiz != null && Boolean.TRUE.equals(raiz.getClientProperty(PROP_OCUPADO))) {
			return;
		}

		Component glassAnterior = null;
		JPanel bloqueio = null;
		if (raiz != null) {
			raiz.putClientProperty(PROP_OCUPADO, Boolean.TRUE);
			glassAnterior = raiz.getGlassPane();
			bloqueio = criarGlassPaneBloqueio();
			raiz.setGlassPane(bloqueio);
			bloqueio.setVisible(true);
		}

		final Component glassOriginal = glassAnterior;
		final JPanel glassBloqueio = bloqueio;

		new SwingWorker<T, Void>() {
			@Override
			protected T doInBackground() throws Exception {
				return tarefa.call();
			}

			@Override
			protected void done() {
				if (raiz != null) {
					if (glassBloqueio != null) {
						glassBloqueio.setVisible(false);
					}
					if (glassOriginal != null) {
						raiz.setGlassPane(glassOriginal);
					}
					raiz.putClientProperty(PROP_OCUPADO, Boolean.FALSE);
				}

				try {
					T resultado = get();
					if (aoConcluir != null) {
						aoConcluir.accept(resultado);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					if (aoFalhar != null) {
						aoFalhar.run();
					}
				} catch (ExecutionException e) {
					erro(pai, mensagemDe(e.getCause()));
					if (aoFalhar != null) {
						aoFalhar.run();
					}
				} catch (RuntimeException e) {
					erro(pai, mensagemDe(e));
					if (aoFalhar != null) {
						aoFalhar.run();
					}
				}
			}
		}.execute();
	}

	private static JPanel criarGlassPaneBloqueio() {
		JPanel painel = new JPanel();
		painel.setOpaque(false);
		painel.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
		painel.addMouseListener(new MouseAdapter() {
		});
		painel.addMouseMotionListener(new MouseMotionAdapter() {
		});
		return painel;
	}
}
