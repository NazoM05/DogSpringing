package dogs.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import dogs.config.AsaasProperties;

class AsaasClienteEncerradoListenerTests {

	/** Gateway falso: registra as referências e falha na que mandarem. */
	static class Gateway implements GatewayPagamento {
		final List<String> apagados = new ArrayList<>();
		String falharEm;

		@Override
		public void apagarContatoDoCliente(String referencia) {
			if (referencia.equals(falharEm)) throw new PagamentoIndisponivelException("fora do ar (teste)");
			apagados.add(referencia);
		}

		@Override public Pix criarPix(SolicitacaoPix s) { throw new UnsupportedOperationException(); }
		@Override public java.util.Optional<Pagamento> consultar(String id) { throw new UnsupportedOperationException(); }
	}

	static final ContaAnonimizadaEvent EVENTO = new ContaAnonimizadaEvent(7L, List.of("DOGP-USR-7", "DOGP-DP-1", "DOGP-DP-2"));

	@Test
	void semAsaasConfiguradoNaoChamaNada() {
		Gateway g = new Gateway();
		new AsaasClienteEncerradoListener(new AsaasProperties(false, null, "", null, null, null), g).aoAnonimizar(EVENTO);
		assertTrue(g.apagados.isEmpty());
	}

	@Test
	void apagaTodosOsCadastrosEUmaFalhaNaoImpedeOsOutros() {
		Gateway g = new Gateway();
		g.falharEm = "DOGP-DP-1";
		new AsaasClienteEncerradoListener(new AsaasProperties(true, null, "chave-teste", null, null, null), g).aoAnonimizar(EVENTO);
		assertEquals(List.of("DOGP-USR-7", "DOGP-DP-2"), g.apagados);
	}
}
