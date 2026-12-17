package dogs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import dogs.model.Categoria;
import dogs.model.Pacote;

class EmbalagemFreteTests {

	@Test
	void umSuporteSomaPesoDaEmbalagemEUsaMedidaDaPeca() {
		Pacote p = EmbalagemFrete.montar(Map.of(Categoria.SUPORTE, 1));
		assertEquals(new Pacote(210, 20, 15, 10), p);
	}

	@Test
	void pecasDiferentesSomamPesoEEmpilhamAltura() {
		Map<Categoria, Integer> unidades = new EnumMap<>(Categoria.class);
		unidades.put(Categoria.CHAVEIRO, 2);
		unidades.put(Categoria.DECORACAO, 1);
		Pacote p = EmbalagemFrete.montar(unidades);
		assertEquals(60 + 2 * 30 + 250, p.pesoGramas());
		assertEquals(20, p.comprimentoCm()); // maior comprimento
		assertEquals(16, p.larguraCm()); // maior largura
		assertEquals(2 * 2 + 18, p.alturaCm()); // alturas somadas
	}

	@Test
	void semItensRespeitaOsMinimosDoPacote() {
		Pacote p = EmbalagemFrete.montar(Map.of());
		assertEquals(new Pacote(60, 16, 11, 2), p);
	}

	@Test
	void alturaTemTeto() {
		Pacote p = EmbalagemFrete.montar(Map.of(Categoria.CASE, 50));
		assertEquals(60, p.alturaCm());
	}

	@Test
	void categoriaNulaContaComoSuporte() {
		Map<Categoria, Integer> unidades = new java.util.HashMap<>();
		unidades.put(null, 1);
		assertEquals(EmbalagemFrete.montar(Map.of(Categoria.SUPORTE, 1)), EmbalagemFrete.montar(unidades));
	}
}
