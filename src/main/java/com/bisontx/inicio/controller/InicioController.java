package com.bisontx.inicio.controller;

import com.bisontx.cancha.model.dto.CanchaFiltro;
import com.bisontx.cancha.service.CanchaService;
import com.bisontx.complejo.model.dto.AliasPagoView;
import com.bisontx.complejo.model.dto.ConfiguracionComplejoForm;
import com.bisontx.complejo.service.ComplejoService;
import com.bisontx.deporte.service.DeporteService;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class InicioController {

	private final ComplejoService complejoService;
	private final CanchaService canchaService;
	private final DeporteService deporteService;

	public InicioController(
		ComplejoService complejoService,
		CanchaService canchaService,
		DeporteService deporteService
	) {
		this.complejoService = complejoService;
		this.canchaService = canchaService;
		this.deporteService = deporteService;
	}

	@GetMapping("/inicio")
	public String inicio(
		@RequestParam(name = "denegado", required = false) @Nullable String denegado,
		Model model
	) {
		ConfiguracionComplejoForm configuracion = complejoService.obtenerFormularioConfiguracion();
		long cantidadAliasActivos = complejoService.listarAlias().stream()
			.filter(AliasPagoView::activo)
			.count();
		long cantidadCanchasActivas = canchaService
			.listarPaginado(new CanchaFiltro(null, null, true), PageRequest.of(0, 1))
			.getTotalElements();
		long cantidadDeportesActivos = deporteService
			.listarPaginado(null, true, PageRequest.of(0, 1))
			.getTotalElements();

		model.addAttribute("rutaActiva", "inicio");
		model.addAttribute("nombreComplejo", configuracion.nombre());
		model.addAttribute("porcentajeSenaSugerido", configuracion.porcentajeSenaSugerido());
		model.addAttribute("cantidadAliasActivos", cantidadAliasActivos);
		model.addAttribute("cantidadCanchasActivas", cantidadCanchasActivas);
		model.addAttribute("cantidadDeportesActivos", cantidadDeportesActivos);

		if (denegado != null) {
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "No tenés permisos suficientes para acceder a esa sección.");
		}
		return "inicio/index";
	}

}
