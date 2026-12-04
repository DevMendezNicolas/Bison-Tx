package com.bisontx.security;

import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

	private final JwtCookieService jwtCookieService;
	private final JwtProvider jwtProvider;
	private final UsuarioRepository usuarioRepository;

	public JwtAuthenticationFilter(
		JwtCookieService jwtCookieService,
		JwtProvider jwtProvider,
		UsuarioRepository usuarioRepository
	) {
		this.jwtCookieService = jwtCookieService;
		this.jwtProvider = jwtProvider;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		String path = request.getServletPath();
		return path.startsWith("/css/")
			|| path.startsWith("/images/")
			|| path.startsWith("/js/")
			|| path.equals("/favicon.ico");
	}

	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain
	) throws ServletException, IOException {
		Optional<String> tokenOpt = jwtCookieService.extraerToken(request);
		if (tokenOpt.isPresent() && SecurityContextHolder.getContext().getAuthentication() == null) {
			Optional<Claims> claimsOpt = jwtProvider.validarYObtenerClaims(tokenOpt.get());
			if (claimsOpt.isPresent()) {
				Claims claims = claimsOpt.get();
				Long userId = claims.get(JwtProvider.CLAIM_USER_ID, Long.class);
				Number tokenVersionClaim = claims.get(JwtProvider.CLAIM_TOKEN_VERSION, Number.class);

				if (userId != null && tokenVersionClaim != null) {
					Optional<Usuario> usuarioOpt = usuarioRepository.findById(userId);
					if (usuarioOpt.isPresent()) {
						Usuario usuario = usuarioOpt.get();
						if (usuario.isActivo() && usuario.getTokenVersion() == tokenVersionClaim.longValue()) {
							CustomUserDetails userDetails = new CustomUserDetails(usuario);
							UsernamePasswordAuthenticationToken authentication =
								new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
							authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
							SecurityContextHolder.getContext().setAuthentication(authentication);
						} else {
							jwtCookieService.limpiarCookie(response);
						}
					} else {
						jwtCookieService.limpiarCookie(response);
					}
				} else {
					jwtCookieService.limpiarCookie(response);
				}
			} else {
				jwtCookieService.limpiarCookie(response);
			}
		}

		filterChain.doFilter(request, response);
	}

}
