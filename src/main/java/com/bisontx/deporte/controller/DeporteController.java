package com.bisontx.deporte.controller;

import com.bisontx.deporte.model.dto.AgregarSugeridosForm;
import com.bisontx.deporte.model.dto.DeporteForm;
import com.bisontx.deporte.service.DeporteService;
import com.bisontx.exception.ReglaNegocioException;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/deportes")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class DeporteController {

	private static final int TAMANIO_PAGINA_DEFECTO = 10;

	private final DeporteService deporteService;

	public DeporteController(DeporteService deporteService) {
		this.deporteService = deporteService;
	}

	@GetMapping
	public String listar(
		@RequestParam(name = "texto", required = false) @Nullable String texto,
		@RequestParam(name = "soloActivos", required = false) @Nullable Boolean soloActivos,
		@PageableDefault(size = TAMANIO_PAGINA_DEFECTO) Pageable pageable,
		@RequestHeader(name = "HX-Request", required = false) @Nullable String hxRequest,
		Model model
	) {
		cargarModeloListado(model, texto, soloActivos, pageable, false);
		if ("true".equalsIgnoreCase(hxRequest)) {
			return "deporte/fragments/lista-deportes :: listaDeportes";
		}
		if (!model.containsAttribute("deporteForm")) {
			model.addAttribute("deporteForm", DeporteForm.vacio());
		}
		return "deporte/index";
	}

	@GetMapping("/nuevo")
	public String cargarDrawerNuevo(Model model) {
		model.addAttribute("deporteForm", DeporteForm.vacio());
		return "deporte/fragments/deporte-drawer :: formularioDeporte";
	}

	@GetMapping("/{id}/editar")
	public String cargarDrawerEditar(@PathVariable("id") Long id, Model model) {
		model.addAttribute("deporteForm", deporteService.obtenerFormulario(id));
		return "deporte/fragments/deporte-drawer :: formularioDeporte";
	}

	@PostMapping("/guardar")
	public String guardar(
		@Valid @ModelAttribute("deporteForm") DeporteForm form,
		BindingResult bindingResult,
		@RequestParam(name = "archivoImagen", required = false) @Nullable MultipartFile archivoImagen,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			cargarModeloListado(model, null, null, PageRequest.of(0, TAMANIO_PAGINA_DEFECTO), true);
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los datos del deporte antes de guardar.");
			return "deporte/index";
		}

		try {
			deporteService.guardar(form, archivoImagen);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				form.id() == null ? "Deporte creado correctamente." : "Deporte actualizado correctamente."
			);
			return "redirect:/deportes";
		} catch (ReglaNegocioException ex) {
			cargarModeloListado(model, null, null, PageRequest.of(0, TAMANIO_PAGINA_DEFECTO), true);
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "deporte/index";
		}
	}

	@PostMapping("/sugeridos")
	public String agregarSugeridos(
		@ModelAttribute AgregarSugeridosForm form,
		RedirectAttributes redirectAttributes
	) {
		try {
			int agregados = deporteService.agregarSugeridos(form.codigosSeguros());
			if (agregados > 0) {
				redirectAttributes.addFlashAttribute("bannerTipo", "exito");
				redirectAttributes.addFlashAttribute(
					"bannerMensaje",
					agregados == 1
						? "Se agregó 1 deporte desde el catálogo rápido."
						: "Se agregaron " + agregados + " deportes desde el catálogo rápido."
				);
			} else {
				redirectAttributes.addFlashAttribute("bannerTipo", "aviso");
				redirectAttributes.addFlashAttribute(
					"bannerMensaje",
					"Los deportes seleccionados ya se encontraban registrados."
				);
			}
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return "redirect:/deportes";
	}

	@PostMapping("/{id}/estado")
	public String cambiarEstado(
		@PathVariable("id") Long id,
		@RequestParam("activo") boolean activo,
		RedirectAttributes redirectAttributes
	) {
		try {
			int canchasAfectadas = deporteService.cambiarEstado(id, activo);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			if (activo) {
				redirectAttributes.addFlashAttribute("bannerMensaje", "Deporte reactivado correctamente.");
			} else if (canchasAfectadas > 0) {
				redirectAttributes.addFlashAttribute(
					"bannerMensaje",
					"Deporte desactivado. Se deshabilitó su asignación en "
						+ canchasAfectadas
						+ (canchasAfectadas == 1 ? " cancha." : " canchas.")
				);
			} else {
				redirectAttributes.addFlashAttribute("bannerMensaje", "Deporte desactivado correctamente.");
			}
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return "redirect:/deportes";
	}

	private void cargarModeloListado(
		Model model,
		@Nullable String texto,
		@Nullable Boolean soloActivos,
		Pageable pageable,
		boolean drawerAbierto
	) {
		model.addAttribute("rutaActiva", "deportes");
		model.addAttribute("paginaDeportes", deporteService.listarPaginado(texto, soloActivos, pageable));
		model.addAttribute("sugeridosDisponibles", deporteService.listarSugeridosDisponibles());
		model.addAttribute("texto", texto != null ? texto.trim() : "");
		model.addAttribute("soloActivos", soloActivos);
		model.addAttribute("drawerAbierto", drawerAbierto);
	}

}
