package login;

public class Clientes extends Pessoa{
	private String senha;
	 
	public Clientes(String nome, String cpf, String telefone, String email) {
	    super(nome, cpf, telefone, email);  
	}

	public Clientes(String nome, String cpf, String telefone, String email, String senha) {
	    super(nome, cpf, telefone, email);
	    this.senha = senha;
	}

	public void setSenha(String senha) {this.senha=senha;}
	public String getSenha() {return senha;}
	
}
