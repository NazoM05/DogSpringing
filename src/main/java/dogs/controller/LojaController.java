package dogs.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dogs.model.CorFilamento;
import dogs.model.Produto;
import dogs.model.Usuario;
import dogs.repository.UsuarioRepository;
import dogs.service.DgPrtService;
import jakarta.servlet.http.HttpSession;

/**
 * Páginas trazidas do projeto ELS (Estilo London Store) e adaptadas ao DogPrinting:
 *   /berzerk        vitrine de produtos
 *   /detalhes/{id}  página do produto
 *   /login          tela de login (sessão simples, sem Spring Security)
 */
@Controller
public class LojaController {

	static final String SESSAO_USUARIO = "usuarioLogado";

	/** Mesma numeração usada no menu de categorias do DogPrinting.html */
	static final Map<Integer, String> CATEGORIAS = new TreeMap<>(Map.of(
			1, "Acessórios Magic",
			2, "Acessórios Pokémon",
			3, "Utilitários",
			4, "Outros"));

	private final DgPrtService service;
	private final UsuarioRepository usuarioRepository;

	public LojaController(DgPrtService service, UsuarioRepository usuarioRepository) {
		this.service = service;
		this.usuarioRepository = usuarioRepository;
	}

	// Disponíveis em todas as páginas deste controller (sidebar, filtros, cores)
	@ModelAttribute
	public void dadosComuns(Model model, HttpSession session) {
		model.addAttribute("usuarioLogado", session.getAttribute(SESSAO_USUARIO));
		model.addAttribute("categorias", CATEGORIAS);
		model.addAttribute("cores", Arrays.asList(CorFilamento.values()));
	}

	@GetMapping("/berzerk")
	public String vitrine(@RequestParam(required = false) Integer categoria,
			@RequestParam(required = false) String busca, Model model) {
		List<Produto> produtos = service.listarVitrine(categoria, busca);
		boolean filtrosAtivos = categoria != null || (busca != null && !busca.isBlank());

		model.addAttribute("listaProdutos", produtos);
		model.addAttribute("categoriaSelecionada", categoria);
		model.addAttribute("categoriaNome", categoria == null ? null : CATEGORIAS.get(categoria));
		model.addAttribute("busca", busca);
		model.addAttribute("filtrosAtivos", filtrosAtivos);
		return "berzerk";
	}

	@GetMapping("/detalhes/{id}")
	public String detalhes(@PathVariable Long id, Model model) {
		Produto produto = service.buscarAtivo(id).orElse(null);
		if (produto == null) {
			return "redirect:/berzerk";
		}
		model.addAttribute("produto", produto);
		model.addAttribute("produtosRecomendados", service.recomendados(produto));
		return "detalhes";
	}

	@GetMapping("/login")
	public String login() {
		return "login";
	}

	/**
	 * Aceita "password" (login.html) ou "senha" (modal antigo do DogPrinting.html).
	 * Senhas em texto puro só servem para estudo: ao colocar no ar, use Spring Security + BCrypt.
	 */
	@PostMapping("/login")
	public String entrar(@RequestParam String username,
			@RequestParam(required = false) String password,
			@RequestParam(required = false) String senha,
			HttpSession session) {
		String senhaDigitada = password != null ? password : senha;
		Usuario usuario = usuarioRepository.findByEmailIgnoreCase(username.trim()).orElse(null);

		boolean ok = usuario != null
				&& senhaDigitada != null
				&& senhaDigitada.equals(usuario.getSenha())
				&& "true".equalsIgnoreCase(usuario.getAtivo());

		if (!ok) {
			return "redirect:/login?error";
		}
		session.setAttribute(SESSAO_USUARIO, usuario);
		return "redirect:/berzerk";
	}

	@GetMapping("/logout")
	public String sair(HttpSession session) {
		session.invalidate();
		return "redirect:/login?logout";
	}
}
