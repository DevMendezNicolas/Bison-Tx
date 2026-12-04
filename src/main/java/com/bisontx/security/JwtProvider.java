package com.bisontx.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.Optional;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

	public static final String CLAIM_USER_ID = "userId";
	public static final String CLAIM_ROL = "rol";
	public static final String CLAIM_NOMBRE = "nombre";
	public static final String CLAIM_TOKEN_VERSION = "tokenVersion";

	private final JwtProperties jwtProperties;
	private final SecretKey secretKey;

	public JwtProvider(JwtProperties jwtProperties) {
		this.jwtProperties = jwtProperties;
		byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.secret().trim());
		if (keyBytes.length < 32) {
			throw new IllegalStateException("JWT_SECRET debe tener al menos 256 bits (32 bytes) en Base64.");
		}
		this.secretKey = Keys.hmacShaKeyFor(keyBytes);
	}

	public String generarToken(CustomUserDetails userDetails, boolean recordarme) {
		long ahora = System.currentTimeMillis();
		long vigenciaMs = recordarme ? jwtProperties.rememberMeExpirationMs() : jwtProperties.expirationMs();
		Date emision = new Date(ahora);
		Date expiracion = new Date(ahora + vigenciaMs);

		return Jwts.builder()
			.subject(userDetails.getEmail())
			.claim(CLAIM_USER_ID, userDetails.getId())
			.claim(CLAIM_ROL, userDetails.getRol().name())
			.claim(CLAIM_NOMBRE, userDetails.getNombre())
			.claim(CLAIM_TOKEN_VERSION, userDetails.getTokenVersion())
			.issuedAt(emision)
			.expiration(expiracion)
			.signWith(secretKey, Jwts.SIG.HS256)
			.compact();
	}

	public Optional<Claims> validarYObtenerClaims(String token) {
		try {
			Claims claims = Jwts.parser()
				.verifyWith(secretKey)
				.build()
				.parseSignedClaims(token)
				.getPayload();
			return Optional.of(claims);
		} catch (JwtException | IllegalArgumentException ex) {
			return Optional.empty();
		}
	}

	public long obtenerDuracionSegundos(boolean recordarme) {
		long vigenciaMs = recordarme ? jwtProperties.rememberMeExpirationMs() : jwtProperties.expirationMs();
		return Math.max(1L, vigenciaMs / 1000L);
	}

}
