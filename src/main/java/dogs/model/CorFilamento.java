package dogs.model;

/**
 * Cores de filamento disponíveis para todos os produtos.
 * O arquivo da imagem é o nome-base do produto (linkImage) + o sufixo: ex. "Case" + "Preta" = /CasePreta.png
 */
public enum CorFilamento {

	PRETO("Preto", "Preta", "#1f1f1f"),
	BRANCO("Branco", "Branca", "#f5f5f5"),
	VERMELHO("Vermelho", "Vermelha", "#c62828"),
	AZUL("Azul", "Azul", "#1e5bb8"),
	DOURADO("Dourado", "Dourada", "#c9a227");

	private final String rotulo;
	private final String sufixoImagem;
	private final String hex;

	CorFilamento(String rotulo, String sufixoImagem, String hex) {
		this.rotulo = rotulo;
		this.sufixoImagem = sufixoImagem;
		this.hex = hex;
	}

	public String getRotulo() {
		return rotulo;
	}

	public String getSufixoImagem() {
		return sufixoImagem;
	}

	public String getHex() {
		return hex;
	}
}
