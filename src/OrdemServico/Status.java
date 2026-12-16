package OrdemServico;

public enum Status {
	NAO_ABERTA("Não aberta"),
	ABERTA("Aberta"),
	EM_MANUTENCAO("Produto em manutenção"),
	FINALIZANDO("Produto sendo finalizado"),
	PRONTO_PARA_RETIRADA("O seu produto esta pronto para retirada");
	
	private String descricao;

    Status(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }

    public static Status doNome(String nome) {
        if (nome != null) {
            for (Status s : values()) {
                if (s.name().equals(nome)) {
                    return s;
                }
            }
        }
        throw new IllegalArgumentException("Status desconhecido: \"" + nome + "\"");
    }
}
