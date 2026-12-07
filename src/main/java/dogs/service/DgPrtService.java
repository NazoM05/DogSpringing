package dogs.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import dogs.model.Produto;
import dogs.repository.DogPrtRepository;

@Service
public class DgPrtService {
	
	private DogPrtRepository dogPrtRepository;	

	public DgPrtService(DogPrtRepository dogPrtRepository) {
		this.dogPrtRepository = dogPrtRepository;
	}



	public List<Produto> listar() {
		List<Produto> lista = new ArrayList<>();
        lista = dogPrtRepository.findAll();
        return lista;
	}
	
	public List<Produto> listarPorCategoria(Integer categoria) {
	    return dogPrtRepository.findByCategoria(categoria);
	}
	
	/** Vitrine (berzerk): só produtos ativos, com filtro opcional de categoria e busca por nome. */
	public List<Produto> listarVitrine(Integer categoria, String busca) {
		String termo = busca == null ? "" : busca.trim().toLowerCase();
		return dogPrtRepository.findAll().stream()
				.filter(Produto::isAtivo)
				.filter(p -> categoria == null || categoria.equals(p.getCategoria()))
				.filter(p -> termo.isEmpty() || (p.getNome() != null && p.getNome().toLowerCase().contains(termo)))
				.toList();
	}

	public Optional<Produto> buscarAtivo(Long id) {
		return dogPrtRepository.findById(id).filter(Produto::isAtivo);
	}

	/** Recomendados na página de detalhes: outros produtos ativos da mesma categoria (até 4). */
	public List<Produto> recomendados(Produto produto) {
		return dogPrtRepository.findByCategoria(produto.getCategoria()).stream()
				.filter(Produto::isAtivo)
				.filter(p -> !p.getId().equals(produto.getId()))
				.limit(4)
				.toList();
	}

	public boolean ativar(Long id) {
		Optional<Produto> produto = dogPrtRepository.findById(id);
		produto.ifPresent(p -> {
			p.setAtivo(true);
			dogPrtRepository.save(p);
		});
		return produto.isPresent();
		
	}

	public boolean desativar(Long id) {
		Optional<Produto> produto = dogPrtRepository.findById(id);
		produto.ifPresent(p -> {
			p.setAtivo(false);
			dogPrtRepository.save(p);
		});
		return produto.isPresent();
		
	}
	
}
