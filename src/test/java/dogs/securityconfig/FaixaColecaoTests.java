package dogs.securityconfig;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** Páginas de coleção abrem com a faixa (foto, nome e frase da campanha). */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:faixa-colecao")
@AutoConfigureMockMvc
class FaixaColecaoTests {

	@Autowired
	MockMvc mvc;

	@Test
	void faixaDaColecaoTrocaOsMarcadoresPelosValoresDasConfiguracoes() throws Exception {
		mvc.perform(get("/colecao/card-games")).andExpect(status().isOk())
				.andExpect(content().string(containsString("sem juros")))
				.andExpect(content().string(not(containsString("{parcelas}"))))
				.andExpect(content().string(not(containsString("{freteSul}"))));
	}

	@Test
	void colecoesFixasMostramAFaixa() throws Exception {
		mvc.perform(get("/colecao/casa-e-escritorio")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")))
				.andExpect(content().string(containsString("organizadores de cabos")))
				.andExpect(content().string(containsString("/img/faixa-casa-e-escritorio.jpg")))
				.andExpect(content().string(containsString("Vaso Geométrico DogPlanter Dourado")))
				.andExpect(content().string(containsString("Suporte de Fone de Ouvido de Mesa Preto")))
				.andExpect(content().string(containsString("Organizador de Cabos de Mesa Branco")));
		mvc.perform(get("/sobre")).andExpect(status().isOk())
				.andExpect(content().string(containsString("href=\"/colecao/casa-e-escritorio\"")));
		mvc.perform(get("/colecao/card-games")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")));
		mvc.perform(get("/colecao/geek")).andExpect(status().isOk())
				.andExpect(content().string(containsString("class=\"faixa-colecao")));
	}
}
