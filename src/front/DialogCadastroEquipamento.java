package front;

import java.awt.BorderLayout;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import OrdemServico.OrdemServico;
import login.Clientes;
import ordemServicoDao.OrdemServicoDAO;
import util.Validacao;

/**
 * Cadastro de equipamentos de um cliente. A janela continua aberta após salvar,
 * para cadastrar vários aparelhos em sequência.
 */
public class DialogCadastroEquipamento extends DialogBase {

	private final OrdemServicoDAO ordemServicoDAO = new OrdemServicoDAO();
	private final Clientes cliente;

	private final JTextField campoProduto = Estilo.campoTexto();
	private final JTextField campoMarca = Estilo.campoTexto();
	private final JTextField campoModelo = Estilo.campoTexto();
	private final JLabel lblResultado = Estilo.texto(" ");

	private int quantidadeSalva = 0;

	public DialogCadastroEquipamento(Window dono, Clientes cliente) {
		super(dono, "Cadastrar equipamento", "Cliente: " + cliente.getNome() + "  •  CPF " + cliente.getCpf());
		this.cliente = cliente;

		Formulario form = new Formulario();
		form.adicionar("Produto *", campoProduto);
		form.adicionarDupla("Marca", campoMarca, "Modelo", campoModelo);
		form.adicionarDica("Depois de salvar, você pode cadastrar outro aparelho.");

		lblResultado.setForeground(Estilo.SUCESSO);
		lblResultado.setFont(Estilo.NEGRITO);
		lblResultado.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

		JPanel conteudo = new JPanel(new BorderLayout());
		conteudo.setOpaque(false);
		conteudo.add(form, BorderLayout.CENTER);
		conteudo.add(lblResultado, BorderLayout.SOUTH);

		JButton salvar = Estilo.botaoSucesso("Salvar equipamento");
		JButton concluir = Estilo.botaoSecundario("Concluir");
		salvar.addActionListener(e -> salvar());
		concluir.addActionListener(e -> dispose());

		montar(conteudo, salvar, concluir);
		setSize(Math.max(getWidth(), 460), getHeight());
	}

	public int getQuantidadeSalva() {
		return quantidadeSalva;
	}

	private void salvar() {
		final String produto = campoProduto.getText().trim();
		final String marca = campoMarca.getText().trim();
		final String modelo = campoModelo.getText().trim();

		if (produto.isEmpty()) {
			Mensagens.aviso(this, "Informe o produto.");
			return;
		}
		if (Validacao.excede(produto, Validacao.MAX_PRODUTO)) {
			Mensagens.aviso(this, "O produto deve ter no máximo " + Validacao.MAX_PRODUTO + " caracteres.");
			return;
		}
		if (Validacao.excede(marca, Validacao.MAX_MARCA)) {
			Mensagens.aviso(this, "A marca deve ter no máximo " + Validacao.MAX_MARCA + " caracteres.");
			return;
		}
		if (Validacao.excede(modelo, Validacao.MAX_MODELO)) {
			Mensagens.aviso(this, "O modelo deve ter no máximo " + Validacao.MAX_MODELO + " caracteres.");
			return;
		}

		Mensagens.executarAcao(this, () -> {
			OrdemServico os = new OrdemServico(produto, marca, modelo, cliente);
			ordemServicoDAO.inserir(os);
			return os;
		}, os -> {
			quantidadeSalva++;
			lblResultado.setText("\u2022 " + quantidadeSalva + " salvo(s). Último: " + produto + " (OS nº " + os.getId() + ")");
			campoProduto.setText("");
			campoMarca.setText("");
			campoModelo.setText("");
			campoProduto.requestFocusInWindow();
		});
	}
}
