package login;

public class Funcionario extends Pessoa {
	private String numeroFuncionario;
	private String senha;
	
	public Funcionario(String nome, String cpf, String telefone, String email, String numeroFuncionario, String senha) {
	    super(nome, cpf, telefone, email);
	    this.numeroFuncionario = numeroFuncionario;
	    this.senha = senha;
	}
	
	public void setNumeroFuncionario(String numeroFuncionario) {this.numeroFuncionario=numeroFuncionario;}
	public String getNumeroFuncionario() {return numeroFuncionario;}
	
	public void setSenha(String senha) {this.senha=senha;}
	public String getSenha() {return senha;}
}
