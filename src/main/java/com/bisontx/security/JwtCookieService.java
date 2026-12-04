package com.bisontx.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public class JwtCookieService {

	private final JwtProperties jwtProperties;

	public JwtCookieService(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
	}

	public void adjuntarCookie(HttpServletResponse response, String token, long maxAgeSeconds) {
		ResponseCookie cookie = ResponseCookie.from(jwtProperties.cookieName(), token)
			.httpOnly(true)
			.secure(jwtProperties.cookieSecure())
			.sameSite("Strict")
			.path("/")
			.maxAge(maxAgeSeconds)
			.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public void limpiarCookie(HttpServletResponse response) {
		ResponseCookie cookie = ResponseCookie.from(jwtProperties.cookieName(), "")
			.httpOnly(true)
			.secure(jwtProperties.cookieSecure())
			.sameSite("Strict")
			.path("/")
			.maxAge(0)
			.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
	}

	public Optional<String> extraerToken(HttpServletRequest request) {
		Cookie[] cookies = request.getCookies();
		if (cookies == null) {
			return Optional.empty();
		}
		for (Cookie cookie : cookies) {
			if (jwtProperties.cookieName().equals(cookie.getName())) {
				String valor = cookie.getValue();
				if (valor != null && !valor.isBlank()) {
					return Optional.of(valor);
				}
			}
		}
		return Optional.empty();
	}

}
