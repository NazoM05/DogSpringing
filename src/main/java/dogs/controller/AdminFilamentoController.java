package dogs.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import dogs.model.Material;
import dogs.service.FilamentoService;
import dogs.service.FilamentoService.FilamentoException;

/** /admin/filamentos: carretéis em estoque, entrada/uso manual e cadastro. Só ADMIN (regra de URL + método). */
@Controller
@PreAuthorize("hasRole('ADMIN')")
public class AdminFilamentoController {

	private final FilamentoService filamentoService;

	public AdminFilamentoController(FilamentoService filamentoService) {
		this.filamentoService = filamentoService;
	}

	@GetMapping("/admin/filamentos")
	public String listar(Model model) {
		model.addAttribute("filamentos", filamentoService.listar());
		model.addAttribute("materiais", Material.values());
		return "admin/filamentos";
	}

	@PostMapping("/admin/filamentos")
	public String cadastrar(@RequestParam(defaultValue = "") String material, @RequestParam(defaultValue = "") String cor,
			@RequestParam(required = false) String marca, @RequestParam(required = false) Integer pesoCarretelGramas,
			@RequestParam(required = false) Integer minimoGramas, RedirectAttributes redirect) {
		try {
			filamentoService.cadastrar(material, cor, marca, pesoCarretelGramas, minimoGramas);
			redirect.addFlashAttribute("sucesso", "Carretel cadastrado.");
		} catch (FilamentoException e) {
			redirect.addFlashAttribute("erro", e.getMessage());
		}
		return "redirect:/admin/filamentos";
	}

	@PostMapping("/admin/filamentos/{id}/ajuste")
	public String ajustar(@PathVariable Long id, @RequestParam(required = false) Integer gramas, RedirectAttributes redirect) {
		try {
			filamentoService.ajustar(id, gramas);
			redirect.addFlashAttribute("sucesso", "Estoque do carretel atualizado.");
		} catch (FilamentoException e) {
			redirect.addFlashAttribute("erro", e.getMessage());
		}
		return "redirect:/admin/filamentos";
	}

	@PostMapping("/admin/filamentos/{id}/excluir")
	public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
		try {
			filamentoService.excluir(id);
			redirect.addFlashAttribute("sucesso", "Carretel removido.");
		} catch (FilamentoException e) {
			redirect.addFlashAttribute("erro", e.getMessage());
		}
		return "redirect:/admin/filamentos";
	}
}
