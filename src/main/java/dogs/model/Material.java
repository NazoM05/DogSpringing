package dogs.model;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

/**
 * Filamento em que a peça é impressa. Gravado pelo nome da constante (no produto, na lista de materiais oferecidos;
 * no item do pedido, o escolhido). O acréscimo soma no preço da peça.
 */
public enum Material {
	PLA("PLA", "0.00", "Fosco, rígido e o mais usado. Bom para peças decorativas e de uso leve."),
	PETG("PETG", "8.00", "Mais resistente a impacto e calor (carro, janela, cozinha)."),
	SILK("PLA Silk", "5.00", "Acabamento acetinado com brilho suave.");

	private final String rotulo;
	private final BigDecimal acrescimo;
	private final String descricao;

	Material(String rotulo, String acrescimo, String descricao) {
		this.rotulo = rotulo;
		this.acrescimo = new BigDecimal(acrescimo);
		this.descricao = descricao;
	}

	public String getRotulo() { return rotulo; }
	public BigDecimal getAcrescimo() { return acrescimo; }
	public String getDescricao() { return descricao; }

	/** Aceita o nome da constante ou o rótulo, sem diferenciar acento, espaço e maiúsculas; desconhecido = null. */
	public static Material deTexto(String texto) {
		if (texto == null || texto.isBlank()) return null;
		String t = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "")
				.replaceAll("[\\s_-]+", "").toUpperCase(Locale.ROOT);
		for (Material m : values()) {
			if (m.name().equals(t) || m.rotulo.replace(" ", "").toUpperCase(Locale.ROOT).equals(t)) return m;
		}
		return null;
	}
}
