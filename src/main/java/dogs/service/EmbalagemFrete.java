package dogs.service;

import java.util.EnumMap;
import java.util.Map;

import dogs.model.Categoria;
import dogs.model.Pacote;

/**
 * Estima peso e medidas do pacote a partir do que está no carrinho. O cadastro de produto ainda não
 * tem peso nem dimensões, então cada categoria tem um tamanho médio (peça impressa já protegida, em gramas e cm).
 * AJUSTE os números abaixo com as medidas reais das suas peças: o preço do frete depende deles.
 */
public final class EmbalagemFrete {

	/** peso (g), comprimento, largura e altura (cm) de UMA peça já embalada. */
	private record Medida(int peso, int comprimento, int largura, int altura) {
	}

	private static final Map<Categoria, Medida> MEDIDAS = new EnumMap<>(Categoria.class);

	static {
		MEDIDAS.put(Categoria.CASE, new Medida(180, 18, 12, 10));
		MEDIDAS.put(Categoria.CHAVEIRO, new Medida(30, 16, 11, 2));
		MEDIDAS.put(Categoria.CONTADOR, new Medida(60, 16, 11, 4));
		MEDIDAS.put(Categoria.DECORACAO, new Medida(250, 20, 16, 18));
		MEDIDAS.put(Categoria.ORGANIZADOR, new Medida(120, 20, 15, 6));
		MEDIDAS.put(Categoria.SUPORTE, new Medida(150, 20, 15, 10));
	}

	/** Peso da caixa/saco de envio, somado uma vez por pedido. */
	private static final int PESO_EMBALAGEM = 60;
	/** Mínimos aceitos pelos Correios para pacote (cm). */
	private static final int MIN_COMPRIMENTO = 16, MIN_LARGURA = 11, MIN_ALTURA = 2;
	/** Teto de altura da pilha (cm), para não gerar uma medida absurda. */
	private static final int MAX_ALTURA = 60;

	private EmbalagemFrete() {
	}

	/**
	 * @param unidadesPorCategoria quantas peças de cada categoria vão no pedido (categoria nula conta como suporte)
	 */
	public static Pacote montar(Map<Categoria, Integer> unidadesPorCategoria) {
		int peso = PESO_EMBALAGEM;
		int comprimento = 0;
		int largura = 0;
		int altura = 0;
		for (Map.Entry<Categoria, Integer> e : unidadesPorCategoria.entrySet()) {
			int qtd = e.getValue() == null ? 0 : e.getValue();
			if (qtd <= 0) {
				continue;
			}
			Medida m = MEDIDAS.getOrDefault(e.getKey() == null ? Categoria.SUPORTE : e.getKey(),
					MEDIDAS.get(Categoria.SUPORTE));
			peso += m.peso() * qtd;
			comprimento = Math.max(comprimento, m.comprimento());
			largura = Math.max(largura, m.largura());
			altura += m.altura() * qtd; // as peças vão empilhadas na caixa
		}
		return new Pacote(peso,
				Math.max(comprimento, MIN_COMPRIMENTO),
				Math.max(largura, MIN_LARGURA),
				Math.min(Math.max(altura, MIN_ALTURA), MAX_ALTURA));
	}
}
