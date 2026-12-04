package com.bisontx.usuario.controller;

import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.security.CustomUserDetails;
import com.bisontx.security.JwtCookieService;
import com.bisontx.security.JwtProvider;
import com.bisontx.usuario.model.dto.CambiarPasswordForm;
import com.bisontx.usuario.model.dto.RestablecerPasswordForm;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.service.RecuperacionPasswordService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PasswordController {

	private final RecuperacionPasswordService recuperacionPasswordService;
	private final JwtProvider jwtProvider;
	private final JwtCookieService jwtCookieService;

	public PasswordController(
		RecuperacionPasswordService recuperacionPasswordService,
		JwtProvider jwtProvider,
		JwtCookieService jwtCookieService
	) {
		this.recuperacionPasswordService = recuperacionPasswordService;
		this.jwtProvider = jwtProvider;
		this.jwtCookieService = jwtCookieService;
	}

	@GetMapping("/cambiar-password")
	public String mostrarCambiarPassword(
		@AuthenticationPrincipal CustomUserDetails usuarioActual,
		Model model
	) {
		if (!model.containsAttribute("cambiarPasswordForm")) {
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
		}
		if (usuarioActual.isDebeCambiarPassword() && !model.containsAttribute("bannerMensaje")) {
			model.addAttribute("bannerTipo", "aviso");
			model.addAttribute(
				"bannerMensaje",
				"Debés definir una nueva contraseña personal antes de operar en el sistema."
			);
		}
		return "auth/cambiar-password";
	}

	@PostMapping("/cambiar-password")
	public String procesarCambiarPassword(
		@AuthenticationPrincipal CustomUserDetails usuarioActual,
		@Valid @ModelAttribute("cambiarPasswordForm") CambiarPasswordForm form,
		BindingResult bindingResult,
		HttpServletResponse response,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los requisitos de la nueva contraseña.");
			return "auth/cambiar-password";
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
			return "redirect:/inicio";
		} catch (ReglaNegocioException ex) {
			model.addAttribute("cambiarPasswordForm", CambiarPasswordForm.vacio());
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "auth/cambiar-password";
		}
	}

	@GetMapping("/restablecer-password")
	public String mostrarRestablecerPassword(
		@RequestParam(name = "token", required = false) @Nullable String token,
		Model model
	) {
		boolean tokenValido = token != null && recuperacionPasswordService.tokenEsValido(token);
		model.addAttribute("tokenValido", tokenValido);
		if (tokenValido && token != null) {
			model.addAttribute("restablecerForm", RestablecerPasswordForm.conToken(token));
		} else {
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "El enlace de recuperación es inválido, ya fue utilizado o expiró.");
		}
		return "auth/restablecer-password";
	}

	@PostMapping("/restablecer-password")
	public String procesarRestablecerPassword(
		@Valid @ModelAttribute("restablecerForm") RestablecerPasswordForm form,
		BindingResult bindingResult,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("tokenValido", recuperacionPasswordService.tokenEsValido(form.token()));
			model.addAttribute("restablecerForm", RestablecerPasswordForm.conToken(form.token()));
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los campos de la nueva contraseña.");
			return "auth/restablecer-password";
		}

		try {
			recuperacionPasswordService.restablecerConToken(
				form.token(),
				form.nuevaPassword(),
				form.confirmacionPassword()
			);
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				"Contraseña restablecida correctamente. Ya podés iniciar sesión."
			);
			return "redirect:/login";
		} catch (ReglaNegocioException ex) {
			model.addAttribute("tokenValido", recuperacionPasswordService.tokenEsValido(form.token()));
			model.addAttribute("restablecerForm", RestablecerPasswordForm.conToken(form.token()));
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", ex.getMessage());
			return "auth/restablecer-password";
		}
	}

}
