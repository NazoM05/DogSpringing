package dogs.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import dogs.model.Filamento;
import dogs.model.ItemPedido;
import dogs.model.Material;
import dogs.model.Pedido;
import dogs.model.Produto;
import dogs.repository.FilamentoRepository;

/** Estoque de filamento: cadastro dos carretéis, ajustes manuais e a baixa automática quando um pedido começa a ser impresso. */
@Service
public class FilamentoService {

	public static class FilamentoException extends RuntimeException {
		public FilamentoException(String mensagem) {
			super(mensagem);
		}
	}

	static final int MAX_GRAMAS = 100_000;

	private final FilamentoRepository repositorio;

	public FilamentoService(FilamentoRepository repositorio) {
		this.repositorio = repositorio;
	}

	@Transactional(readOnly = true)
	public List<Filamento> listar() {
		return repositorio.findAllByOrderByMaterialAscCorAsc();
	}

	@Transactional(readOnly = true)
	public long totalAcabando() {
		return repositorio.findAll().stream().filter(Filamento::isAcabando).count();
	}

	@Transactional
	public Filamento cadastrar(String material, String cor, String marca, Integer pesoCarretel, Integer minimo) {
		Material m = Material.deTexto(material);
		String c = cor == null ? "" : cor.trim();
		if (m == null) throw new FilamentoException("Escolha o material.");
		if (c.isEmpty() || c.length() > 50) throw new FilamentoException("Informe a cor (até 50 caracteres).");
		int peso = pesoCarretel == null ? 1000 : pesoCarretel;
		int min = minimo == null ? 200 : minimo;
		if (peso < 1 || peso > MAX_GRAMAS || min < 0 || min > MAX_GRAMAS) throw new FilamentoException("Peso fora da faixa.");
		Filamento f = new Filamento();
		f.setMaterial(m);
		f.setCor(c.substring(0, 1).toUpperCase() + c.substring(1));
		f.setMarca(marca == null || marca.isBlank() ? null : marca.trim().substring(0, Math.min(marca.trim().length(), 60)));
		f.setPesoCarretelGramas(peso);
		f.setRestanteGramas(peso);
		f.setMinimoGramas(min);
		return repositorio.save(f);
	}

	/** Soma (entrada, ex.: carretel novo) ou subtrai (uso, perda) gramas. O restante nunca fica negativo. */
	@Transactional
	public Filamento ajustar(Long id, Integer gramas) {
		Filamento f = repositorio.findById(id).orElseThrow(() -> new FilamentoException("Carretel não encontrado."));
		if (gramas == null || gramas == 0 || Math.abs(gramas) > MAX_GRAMAS) throw new FilamentoException("Informe as gramas (ex.: 1000 ou -50).");
		int novo = Math.max(0, f.getRestanteGramas() + gramas);
		f.setRestanteGramas(novo);
		if (novo > f.getPesoCarretelGramas()) f.setPesoCarretelGramas(novo); // carretel novo maior que o anterior
		return repositorio.save(f);
	}

	@Transactional
	public void excluir(Long id) {
		if (!repositorio.existsById(id)) throw new FilamentoException("Carretel não encontrado.");
		repositorio.deleteById(id);
	}

	/**
	 * Desconta o filamento das peças do pedido: peso da ficha técnica x quantidade, do carretel com mais filamento
	 * no material e na cor da peça. Devolve o resumo para o histórico do pedido (ou null se nada tinha peso).
	 */
	@Transactional
	public String darBaixa(Pedido pedido) {
		Map<String, Integer> porCarretel = new LinkedHashMap<>();
		List<String> semCarretel = new ArrayList<>();
		for (ItemPedido item : pedido.getItens()) {
			Produto produto = item.getProduto();
			if (produto == null || produto.getPesoGramas() == null || produto.getPesoGramas() <= 0) continue;
			Material material = Material.deTexto(item.getMaterial());
			if (material == null) material = produto.getMateriaisDisponiveis().get(0);
			String cor = produto.getCor() == null ? "" : produto.getCor().trim();
			int gramas = produto.getPesoGramas() * item.getQuantidade();
			Filamento carretel = null;
			for (Filamento f : repositorio.findAllByMaterialOrderByRestanteGramasDesc(material)) {
				if (f.getCor().equalsIgnoreCase(cor)) {
					carretel = f;
					break;
				}
			}
			String nome = material.getRotulo() + " " + (cor.isEmpty() ? "sem cor" : cor);
			if (carretel == null) {
				semCarretel.add(nome);
				continue;
			}
			carretel.setRestanteGramas(Math.max(0, carretel.getRestanteGramas() - gramas));
			repositorio.save(carretel);
			porCarretel.merge(nome, gramas, Integer::sum);
		}
		if (porCarretel.isEmpty() && semCarretel.isEmpty()) return null;
		StringBuilder sb = new StringBuilder();
		if (!porCarretel.isEmpty()) {
			sb.append("Filamento descontado: ");
			porCarretel.forEach((nome, g) -> sb.append(g).append(" g de ").append(nome).append(", "));
			sb.setLength(sb.length() - 2);
			sb.append('.');
		}
		if (!semCarretel.isEmpty()) {
			sb.append(sb.isEmpty() ? "" : " ").append("Sem carretel cadastrado de ").append(String.join(", ", semCarretel)).append('.');
		}
		return sb.toString();
	}
}
