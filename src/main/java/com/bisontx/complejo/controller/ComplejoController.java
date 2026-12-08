package com.bisontx.complejo.controller;

import com.bisontx.complejo.model.dto.AliasPagoForm;
import com.bisontx.complejo.model.dto.ConfiguracionComplejoForm;
import com.bisontx.complejo.service.ComplejoService;
import com.bisontx.exception.ReglaNegocioException;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/complejo")
@PreAuthorize("hasRole('SUPER_ADMIN')")
public class ComplejoController {

	private final ComplejoService complejoService;

	public ComplejoController(ComplejoService complejoService) {
		this.complejoService = complejoService;
	}

	@GetMapping
	public String mostrarConfiguracion(Model model) {
		cargarModeloBase(model, false);
		if (!model.containsAttribute("complejoForm")) {
			model.addAttribute("complejoForm", complejoService.obtenerFormularioConfiguracion());
		}
		if (!model.containsAttribute("aliasForm")) {
			model.addAttribute("aliasForm", AliasPagoForm.vacio());
		}
		return "complejo/index";
	}

	@PostMapping
	public String guardarConfiguracion(
		@Valid @ModelAttribute("complejoForm") ConfiguracionComplejoForm form,
		BindingResult bindingResult,
		@RequestParam(name = "archivoLogo", required = false) @Nullable MultipartFile archivoLogo,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			cargarModeloBase(model, false);
			model.addAttribute("aliasForm", AliasPagoForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los datos de configuración del complejo.");
			return "complejo/index";
		}

		try {
			complejoService.actualizarConfiguracion(form, archivoLogo);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute("bannerMensaje", "Configuración del complejo actualizada.");
			return "redirect:/complejo";
		} catch (ReglaNegocioException ex) {
			cargarModeloBase(model, false);
			model.addAttribute("aliasForm", AliasPagoForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "complejo/index";
		}
	}

	@GetMapping("/alias/nuevo")
	public String cargarDrawerNuevoAlias(Model model) {
		model.addAttribute("aliasForm", AliasPagoForm.vacio());
		return "complejo/fragments/alias-drawer :: formularioAlias";
	}

	@GetMapping("/alias/{id}/editar")
	public String cargarDrawerEditarAlias(@PathVariable("id") Long id, Model model) {
		model.addAttribute("aliasForm", complejoService.obtenerFormularioAlias(id));
		return "complejo/fragments/alias-drawer :: formularioAlias";
	}

	@PostMapping("/alias/guardar")
	public String guardarAlias(
		@Valid @ModelAttribute("aliasForm") AliasPagoForm form,
		BindingResult bindingResult,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			cargarModeloBase(model, true);
			model.addAttribute("complejoForm", complejoService.obtenerFormularioConfiguracion());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los campos del alias de pago.");
			return "complejo/index";
		}

		try {
			complejoService.guardarAlias(form);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				form.id() == null ? "Alias de cobro agregado correctamente." : "Alias de cobro actualizado."
			);
			return "redirect:/complejo";
		} catch (ReglaNegocioException ex) {
			cargarModeloBase(model, true);
			model.addAttribute("complejoForm", complejoService.obtenerFormularioConfiguracion());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "complejo/index";
		}
	}

	@PostMapping("/alias/{id}/principal")
	public String marcarAliasPrincipal(
		@PathVariable("id") Long id,
		RedirectAttributes redirectAttributes
	) {
		try {
			complejoService.marcarComoPrincipal(id);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute("bannerMensaje", "Alias marcado como principal.");
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return "redirect:/complejo";
	}

	@PostMapping("/alias/{id}/estado")
	public String cambiarEstadoAlias(
		@PathVariable("id") Long id,
		@RequestParam("activo") boolean activo,
		RedirectAttributes redirectAttributes
	) {
		try {
			complejoService.cambiarEstadoAlias(id, activo);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				activo ? "Alias reactivado correctamente." : "Alias desactivado correctamente."
			);
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return "redirect:/complejo";
	}

	private void cargarModeloBase(Model model, boolean drawerAbierto) {
		model.addAttribute("rutaActiva", "complejo");
		model.addAttribute("aliasLista", complejoService.listarAlias());
		model.addAttribute("drawerAbierto", drawerAbierto);
	}

}
