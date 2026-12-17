package dogs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class CategoriaBuscaTests {

	@Test
	void nomeDaCategoriaNoSingularPluralSemAcentoViraACategoria() {
		assertEquals(Categoria.SUPORTE, Categoria.daBusca("suportes"));
		assertEquals(Categoria.SUPORTE, Categoria.daBusca(" Suporte "));
		assertEquals(Categoria.CHAVEIRO, Categoria.daBusca("CHAVEIROS"));
		assertEquals(Categoria.DECORACAO, Categoria.daBusca("decoração"));
		assertEquals(Categoria.DECORACAO, Categoria.daBusca("Decoracao"));
		assertEquals(Categoria.ORGANIZADOR, Categoria.daBusca("organizadores"));
		assertEquals(Categoria.CASE, Categoria.daBusca("cases"));
		assertEquals(Categoria.CONTADOR, Categoria.daBusca("contadores"));
		assertEquals(Categoria.CONTADOR, Categoria.daBusca("dados"));
	}

	@Test
	void buscaQueNaoESoACategoriaContinuaBuscaPorNome() {
		assertNull(Categoria.daBusca("suporte preto"));
		assertNull(Categoria.daBusca("pokébola"));
		assertNull(Categoria.daBusca("e"));
		assertNull(Categoria.daBusca(""));
		assertNull(Categoria.daBusca(null));
	}
}
