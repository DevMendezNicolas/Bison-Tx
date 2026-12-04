package com.bisontx.inicio.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class InicioController {

	@GetMapping("/inicio")
	public String inicio(
		@RequestParam(name = "denegado", required = false) String denegado,
		Model model
	) {
		model.addAttribute("rutaActiva", "inicio");
		if (denegado != null) {
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "No tenés permisos suficientes para acceder a esa sección.");
		}
		return "inicio/index";
	}

}
