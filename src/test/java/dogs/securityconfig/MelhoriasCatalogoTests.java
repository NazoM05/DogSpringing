package dogs.securityconfig;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import dogs.model.Categoria;
import dogs.model.Produto;
import dogs.repository.ProdutoRepository;
import dogs.service.ProdutoService;

/** Busca em tudo com correção, "Combina com", outras cores, alerta de estoque e exportação CSV. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:melhorias-catalogo")
@AutoConfigureMockMvc
class MelhoriasCatalogoTests {

	@Autowired
	MockMvc mvc;
	@Autowired
	ProdutoRepository produtoRepository;
	@Autowired
	ProdutoService produtoService;

	@Test
	void buscaDaHomeAchaPecasDasColecoesECorrigeDigitacao() throws Exception {
		mvc.perform(get("/home").param("busca", "Commander")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Case Commander +100 Preto")));
		mvc.perform(get("/home").param("busca", "chaverio")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Mostrando resultados para")))
				.andExpect(content().string(containsString("Chaveiro Pikachu 3D")));
		mvc.perform(get("/home").param("busca", "Pikachu")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Chaveiro Pikachu 3D Azul")));
	}

	@Test
	void filtroAceitaVariasCategoriasAoMesmoTempo() throws Exception {
		org.junit.jupiter.api.Assertions.assertEquals(java.util.List.of(Categoria.ORGANIZADOR, Categoria.SUPORTE),
				Categoria.listaDeTexto("suporte,ORGANIZADOR,,sapato,organizador"));
		var pagina = produtoService.filtrarCategorias("", java.util.List.of(Categoria.ORGANIZADOR, Categoria.CHAVEIRO), null,
				dogs.model.Ordenacao.PADRAO, 0, false, null);
		org.junit.jupiter.api.Assertions.assertTrue(pagina.getTotalElements() > 0);
		org.junit.jupiter.api.Assertions.assertTrue(pagina.getContent().stream()
				.allMatch(p -> p.getCategoria() == Categoria.ORGANIZADOR || p.getCategoria() == Categoria.CHAVEIRO));
		org.junit.jupiter.api.Assertions.assertTrue(pagina.getContent().stream().anyMatch(p -> p.getCategoria() == Categoria.ORGANIZADOR)
				&& pagina.getContent().stream().anyMatch(p -> p.getCategoria() == Categoria.CHAVEIRO));
		mvc.perform(get("/home").param("categoria", "ORGANIZADOR").param("categoria", "CHAVEIRO")).andExpect(status().isOk())
				.andExpect(content().string(containsString("2 selecionadas")))
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("novidades-trilho"))));
	}

	@Test
	void homeMostraCarrosselDeNovidadesSoNaPrimeiraPaginaSemFiltro() throws Exception {
		var novidades = produtoService.novidades(15);
		org.junit.jupiter.api.Assertions.assertEquals(15, novidades.size());
		org.junit.jupiter.api.Assertions.assertTrue(novidades.stream().noneMatch(Produto::isOutlet));
		mvc.perform(get("/home")).andExpect(status().isOk())
				.andExpect(content().string(containsString("novidades-trilho")))
				.andExpect(content().string(containsString(novidades.get(0).getNome())));
		mvc.perform(get("/home").param("busca", "vaso")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("novidades-trilho"))));
		mvc.perform(get("/home").param("pagina", "2")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.not(containsString("novidades-trilho"))));
	}

	@Test
	void completeOLookSugerePecasQueCombinamDaMesmaColecao() throws Exception {
		Produto organizador = produtoRepository.findByNome("Organizador de Cabos de Mesa Preto").orElseThrow();
		var sugestoes = produtoService.completeOLook(organizador, 4);
		org.junit.jupiter.api.Assertions.assertEquals(4, sugestoes.size());
		org.junit.jupiter.api.Assertions.assertTrue(sugestoes.stream().allMatch(p -> organizador.getColecao().equals(p.getColecao())));
		org.junit.jupiter.api.Assertions.assertEquals(Categoria.SUPORTE, sugestoes.get(0).getCategoria(),
				"organizador pede suporte primeiro");
		org.junit.jupiter.api.Assertions.assertTrue(sugestoes.stream().noneMatch(p -> p.getId().equals(organizador.getId())));
		mvc.perform(get("/detalhes/" + organizador.getId())).andExpect(status().isOk())
				.andExpect(content().string(containsString("Combina com")))
				// as outras cores da mesma peça aparecem como bolinhas que levam à página de cada cor
				.andExpect(content().string(containsString("class=\"detalhes-cores\"")))
				.andExpect(content().string(containsString("title=\"Dourado\"")));
	}

	@Test
	void dashboardMostraEstoqueBaixoECsvSaiParaOAdmin() throws Exception {
		mvc.perform(get("/admin/dashboard").with(user("admin").roles("ADMIN"))).andExpect(status().isOk())
				.andExpect(content().string(containsString("Exportar pedidos (CSV)")));
		mvc.perform(get("/admin/relatorios/pedidos.csv").with(user("admin").roles("ADMIN")))
				.andExpect(status().isOk())
				.andExpect(header().string("Content-Type", startsWith("text/csv")))
				.andExpect(header().string("Content-Disposition", containsString("pedidos")))
				.andExpect(content().string(containsString("Pedido;Data;Situação;Cliente")));
		mvc.perform(get("/admin/relatorios/pedidos.csv").with(user("cliente").roles("USUARIO")))
				.andExpect(result -> {
					if (result.getResponse().getStatus() == 200) {
						throw new AssertionError("cliente não pode baixar o CSV");
					}
				});
	}

	@Test
	void estoqueBaixoListaEsgotadosPrimeiro() {
		var lista = produtoService.estoqueBaixo(2);
		for (int i = 1; i < lista.size(); i++) {
			org.junit.jupiter.api.Assertions.assertTrue(lista.get(i - 1).quantidade() <= lista.get(i).quantidade());
		}
		org.junit.jupiter.api.Assertions.assertTrue(lista.stream().allMatch(e -> e.quantidade() <= 2));
	}

	@Test
	void buscarONomeDeUmaCategoriaAbreAVitrineComOFiltroMarcado() throws Exception {
		mvc.perform(get("/home").param("busca", "suportes"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", "/home?categoria=SUPORTE"));
		mvc.perform(get("/pesquisa").param("p", "Chaveiros").param("origem", "404"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", "/home?categoria=CHAVEIRO"));
		mvc.perform(get("/home").param("busca", "suporte preto")).andExpect(status().isOk());
	}

	@Test
	void fraseSecretaNaBuscaAbreASessaoDaMatilha() throws Exception {
		mvc.perform(get("/home").param("busca", "Aproveitando o Assunto")).andExpect(status().isOk())
				.andExpect(content().string(containsString("Sessão da Matilha")))
				.andExpect(content().string(containsString("letraA")))
				.andExpect(content().string(containsString("Aproveitando o assunto, nesse fim de semana eu assisti")));
		mvc.perform(get("/pesquisa").param("p", "aproveitando o assunto").param("origem", "404"))
				.andExpect(status().is3xxRedirection())
				.andExpect(header().string("Location", startsWith("/home?busca=aproveitando")));
	}
}
