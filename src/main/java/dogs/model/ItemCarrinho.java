package dogs.model;

/** Item vindo do carrinho do navegador: produto, tamanho, quantidade e material escolhido (null = o padrão da peça). */
public record ItemCarrinho(Long produtoId, String tamanho, int quantidade, String material) {

	public ItemCarrinho(Long produtoId, String tamanho, int quantidade) {
		this(produtoId, tamanho, quantidade, null);
	}
}
