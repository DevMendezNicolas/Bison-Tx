package com.bisontx.usuario.controller;

import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.security.CustomUserDetails;
import com.bisontx.security.JwtCookieService;
import com.bisontx.security.JwtProvider;
import com.bisontx.usuario.model.dto.CambiarPasswordForm;
import com.bisontx.usuario.model.dto.MiPerfilForm;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.service.PerfilUsuarioService;
import com.bisontx.usuario.service.PerfilUsuarioService.ResultadoActualizacionPerfil;
import com.bisontx.usuario.service.RecuperacionPasswordService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/mi-perfil")
public class PerfilController {

	private final PerfilUsuarioService perfilUsuarioService;
	private final RecuperacionPasswordService recuperacionPasswordService;
	private final JwtProvider jwtProvider;
	private final JwtCookieService jwtCookieService;

	public PerfilController(
		PerfilUsuarioService perfilUsuarioService,
		RecuperacionPasswordService recuperacionPasswordService,
		JwtProvider jwtProvider,
		JwtCookieService jwtCookieService
	) {
		this.perfilUsuarioService = perfilUsuarioService;
		this.recuperacionPasswordService = recuperacionPasswordService;
		this.jwtProvider = jwtProvider;
		this.jwtCookieService = jwtCookieService;
	}

	@GetMapping
	public String mostrarMiPerfil(
		@AuthenticationPrincipal CustomUserDetails usuarioActual,
		Model model
	) {
		cargarVistaBase(usuarioActual.getId(), model);
		if (!model.containsAttribute("miPerfilForm")) {
			model.addAttribute("miPerfilForm", perfilUsuarioService.obtenerFormularioPerfil(usuarioActual.getId()));
		}
		if (!model.containsAttribute("cambiarPasswordForm")) {
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
		}
		return "usuario/mi-perfil";
	}

	@PostMapping("/datos")
	public String actualizarDatos(
		@AuthenticationPrincipal CustomUserDetails usuarioActual,
		@Valid @ModelAttribute("miPerfilForm") MiPerfilForm form,
		BindingResult bindingResult,
		HttpServletResponse response,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			cargarVistaBase(usuarioActual.getId(), model);
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los datos personales ingresados.");
			return "usuario/mi-perfil";
		}

		try {
			ResultadoActualizacionPerfil resultado = perfilUsuarioService.actualizarPerfil(
				usuarioActual.getId(),
				form
			);
			if (resultado.tokenRenovado()) {
				CustomUserDetails nuevosDetalles = new CustomUserDetails(resultado.usuario());
				String nuevoToken = jwtProvider.generarToken(nuevosDetalles, false);
				jwtCookieService.adjuntarCookie(response, nuevoToken, jwtProvider.obtenerDuracionSegundos(false));
			}

			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute("bannerMensaje", "Tus datos personales fueron actualizados.");
			return "redirect:/mi-perfil";
		} catch (ReglaNegocioException ex) {
			cargarVistaBase(usuarioActual.getId(), model);
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "usuario/mi-perfil";
		}
	}

	@PostMapping("/password")
	public String actualizarPassword(
		@AuthenticationPrincipal CustomUserDetails usuarioActual,
		@Valid @ModelAttribute("cambiarPasswordForm") CambiarPasswordForm form,
		BindingResult bindingResult,
		HttpServletResponse response,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			cargarVistaBase(usuarioActual.getId(), model);
			model.addAttribute("miPerfilForm", perfilUsuarioService.obtenerFormularioPerfil(usuarioActual.getId()));
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los requisitos de la nueva contraseña.");
			return "usuario/mi-perfil";
		}

		try {
			Usuario usuarioActualizado = recuperacionPasswordService.cambiarPasswordPropia(
				usuarioActual.getId(),
				form.passwordActual(),
				form.nuevaPassword(),
				form.confirmacionPassword()
			);
			CustomUserDetails nuevosDetalles = new CustomUserDetails(usuarioActualizado);
			String nuevoToken = jwtProvider.generarToken(nuevosDetalles, false);
			jwtCookieService.adjuntarCookie(response, nuevoToken, jwtProvider.obtenerDuracionSegundos(false));

			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute("bannerMensaje", "Tu contraseña se actualizó correctamente.");
			return "redirect:/mi-perfil";
		} catch (ReglaNegocioException ex) {
			cargarVistaBase(usuarioActual.getId(), model);
			model.addAttribute("miPerfilForm", perfilUsuarioService.obtenerFormularioPerfil(usuarioActual.getId()));
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "usuario/mi-perfil";
		}
	}

	private void cargarVistaBase(Long usuarioId, Model model) {
		model.addAttribute("rutaActiva", "mi-perfil");
		model.addAttribute("perfilView", perfilUsuarioService.obtenerVistaPerfil(usuarioId));
	}

}
