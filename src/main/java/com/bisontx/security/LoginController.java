package com.bisontx.security;

import com.bisontx.usuario.repository.UsuarioRepository;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import org.jspecify.annotations.Nullable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

	private final AuthenticationManager authenticationManager;
	private final JwtProvider jwtProvider;
	private final JwtCookieService jwtCookieService;
	private final UsuarioRepository usuarioRepository;

	public LoginController(
		AuthenticationManager authenticationManager,
		JwtProvider jwtProvider,
		JwtCookieService jwtCookieService,
		UsuarioRepository usuarioRepository
	) {
		this.authenticationManager = authenticationManager;
		this.jwtProvider = jwtProvider;
		this.jwtCookieService = jwtCookieService;
		this.usuarioRepository = usuarioRepository;
	}

	@GetMapping("/")
	public String raiz(@AuthenticationPrincipal @Nullable CustomUserDetails usuarioActual) {
		if (usuarioActual != null) {
			return usuarioActual.isDebeCambiarPassword() ? "redirect:/cambiar-password" : "redirect:/inicio";
		}
		return "redirect:/login";
	}

	@GetMapping("/login")
	public String mostrarLogin(
		@RequestParam(name = "expirada", required = false) @Nullable String expirada,
		@RequestParam(name = "logout", required = false) @Nullable String logout,
		Model model
	) {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)) {
			return "redirect:/inicio";
		}
		if (!model.containsAttribute("loginForm")) {
			model.addAttribute("loginForm", LoginForm.vacio());
		}
		if (expirada != null) {
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Tu sesión venció o fue cerrada. Volvé a iniciar sesión.");
		} else if (logout != null) {
			model.addAttribute("bannerTipo", "exito");
			model.addAttribute("bannerMensaje", "Cerraste sesión correctamente.");
		}
		return "auth/login";
	}

	@PostMapping("/login")
	public String procesarLogin(
		@Valid @ModelAttribute("loginForm") LoginForm loginForm,
		BindingResult bindingResult,
		HttpServletResponse response,
		RedirectAttributes redirectAttributes,
		Model model
	) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("loginForm", new LoginForm(loginForm.email(), "", loginForm.recordarme()));
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Revisá los campos ingresados para iniciar sesión.");
			return "auth/login";
		}

		try {
			Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(loginForm.email().trim().toLowerCase(), loginForm.password())
			);
			CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

			usuarioRepository.findById(userDetails.getId()).ifPresent(usuario -> {
				usuario.setUltimoAcceso(LocalDateTime.now());
				usuarioRepository.save(usuario);
			});

			String token = jwtProvider.generarToken(userDetails, loginForm.recordarme());
			long duracionSegundos = jwtProvider.obtenerDuracionSegundos(loginForm.recordarme());
			jwtCookieService.adjuntarCookie(response, token, duracionSegundos);

			if (userDetails.isDebeCambiarPassword()) {
				redirectAttributes.addFlashAttribute("bannerTipo", "aviso");
				redirectAttributes.addFlashAttribute(
					"bannerMensaje",
					"Por seguridad debés actualizar tu contraseña antes de continuar."
				);
				return "redirect:/cambiar-password";
			}

			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute("bannerMensaje", "Bienvenido, " + userDetails.getNombreCompleto() + ".");
			return "redirect:/inicio";
		} catch (DisabledException | LockedException ex) {
			model.addAttribute("loginForm", new LoginForm(loginForm.email(), "", loginForm.recordarme()));
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Tu usuario se encuentra desactivado. Consultá con el Super Administrador.");
			return "auth/login";
		} catch (BadCredentialsException ex) {
			model.addAttribute("loginForm", new LoginForm(loginForm.email(), "", loginForm.recordarme()));
			model.addAttribute("bannerTipo", "error");
			model.addAttribute("bannerMensaje", "Correo electrónico o contraseña incorrectos.");
			return "auth/login";
		}
	}

	@PostMapping("/cerrar-sesion")
	public String cerrarSesion(
		@AuthenticationPrincipal @Nullable CustomUserDetails usuarioActual,
		HttpServletResponse response
	) {
		if (usuarioActual != null) {
			usuarioRepository.findById(usuarioActual.getId()).ifPresent(usuario -> {
				usuario.incrementarTokenVersion();
				usuarioRepository.save(usuario);
			});
		}
		jwtCookieService.limpiarCookie(response);
		SecurityContextHolder.clearContext();
		return "redirect:/login?logout";
	}

}
