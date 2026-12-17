package dogs.securityconfig;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** As páginas de coleção são públicas: quem não está logado abre todas sem ser mandado para o login. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:colecao-publica")
@AutoConfigureMockMvc
class ColecaoAcessoPublicoTests {

	@Autowired
	MockMvc mvc;

	@Test
	void visitanteAbreAsTresColecoesSemLogin() throws Exception {
		for (String caminho : new String[] { "/colecao/card-games", "/colecao/geek", "/colecao/casa-e-escritorio" }) {
			mvc.perform(get(caminho)).andExpect(status().isOk());
		}
	}

	@Test
	void colecoesTrazSoOsProdutosDelasEMenuComAsNovasAbas() throws Exception {
		mvc.perform(get("/colecao/geek")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Suporte de Celular Pokébola Preto")))
				.andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("Case Commander +100"))))
				.andExpect(content().string(org.hamcrest.Matchers.containsString("/colecao/casa-e-escritorio")));
		mvc.perform(get("/colecao/casa-e-escritorio")).andExpect(status().isOk())
				.andExpect(content().string(org.hamcrest.Matchers.containsString("Vaso Geométrico DogPlanter Preto")));
	}

	@Test
	void carrosselDeCampanhasNaoApareceNasColecoes() throws Exception {
		mvc.perform(get("/colecao/geek")).andExpect(content()
				.string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("data-promo-carrossel"))));
	}
}
