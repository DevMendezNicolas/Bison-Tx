package com.bisontx.cancha.controller;

import com.bisontx.cancha.model.dto.CanchaFiltro;
import com.bisontx.cancha.model.dto.CanchaForm;
import com.bisontx.cancha.model.dto.CanchaResumenView;
import com.bisontx.cancha.model.entity.TipoSuperficie;
import com.bisontx.cancha.service.CanchaService;
import com.bisontx.exception.ReglaNegocioException;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/canchas")
public class CanchaController {

	private static final int MAX_PAGE_SIZE = 50;

	private final CanchaService canchaService;

	public CanchaController(CanchaService canchaService) {
		this.canchaService = canchaService;
	}

	@GetMapping
	public String listarCanchas(
		@RequestParam(name = "texto", required = false) @Nullable String texto,
		@RequestParam(name = "deporteId", required = false) @Nullable Long deporteId,
		@RequestParam(name = "soloActivas", required = false) @Nullable Boolean soloActivas,
		@PageableDefault(size = 10) Pageable pageable,
		@RequestHeader(name = "HX-Request", required = false) @Nullable String hxRequest,
		Model model
	) {
		int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
		Pageable pageableLimitado = PageRequest.of(Math.max(pageable.getPageNumber(), 0), size, pageable.getSort());

		CanchaFiltro filtro = new CanchaFiltro(texto, deporteId, soloActivas);
		Page<CanchaResumenView> paginaCanchas = canchaService.listarPaginado(filtro, pageableLimitado);

		model.addAttribute("rutaActiva", "canchas");
		model.addAttribute("paginaCanchas", paginaCanchas);
		model.addAttribute("deportesFiltro", canchaService.listarDeportesFiltro());
		model.addAttribute("texto", texto != null ? texto.trim() : "");
		model.addAttribute("deporteId", deporteId);
		model.addAttribute("soloActivas", soloActivas);

		if ("true".equalsIgnoreCase(hxRequest)) {
			return "cancha/fragments/grilla :: grillaCanchas";
		}
		return "cancha/index";
	}

	@GetMapping("/nueva")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public String mostrarFormularioNueva(Model model) {
		cargarModeloFormulario(model, false);
		model.addAttribute("canchaForm", canchaService.obtenerFormularioNuevo());
		return "cancha/formulario";
	}

	@GetMapping("/{id}/editar")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public String mostrarFormularioEditar(
		@PathVariable("id") Long id,
		Model model,
		RedirectAttributes redirectAttributes
	) {
		try {
			CanchaForm form = canchaService.obtenerFormularioEdicion(id);
			cargarModeloFormulario(model, true);
			model.addAttribute("canchaForm", form);
			return "cancha/formulario";
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
			return "redirect:/canchas";
		}
	}

	@PostMapping("/guardar")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public String guardarCancha(
		@Valid @ModelAttribute("canchaForm") CanchaForm form,
		BindingResult bindingResult,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		boolean esEdicion = form.getId() != null;

		if (bindingResult.hasErrors()) {
			canchaService.completarDatosFormulario(form);
			cargarModeloFormulario(model, esEdicion);
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los campos del formulario de la cancha.");
			return "cancha/formulario";
		}

		try {
			canchaService.guardar(form);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				esEdicion ? "Cancha actualizada correctamente." : "Cancha creada correctamente."
			);
			return "redirect:/canchas";
		} catch (ReglaNegocioException ex) {
			canchaService.completarDatosFormulario(form);
			cargarModeloFormulario(model, esEdicion);
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "cancha/formulario";
		}
	}

	@PostMapping("/{id}/estado")
	@PreAuthorize("hasRole('SUPER_ADMIN')")
	public String cambiarEstadoCancha(
		@PathVariable("id") Long id,
		@RequestParam("activo") boolean activo,
		RedirectAttributes redirectAttributes
	) {
		try {
			canchaService.cambiarEstado(id, activo);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				activo ? "Cancha reactivada correctamente." : "Cancha desactivada correctamente."
			);
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return "redirect:/canchas";
	}

	private void cargarModeloFormulario(Model model, boolean esEdicion) {
		model.addAttribute("rutaActiva", "canchas");
		model.addAttribute("esEdicion", esEdicion);
		model.addAttribute("tiposSuperficie", TipoSuperficie.values());
	}

}
