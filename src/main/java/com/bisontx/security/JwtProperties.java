package com.bisontx.security;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(
	@NotBlank(message = "JWT_SECRET es obligatorio")
	String secret,
	@Min(60000)
	long expirationMs,
	@Min(60000)
	long rememberMeExpirationMs,
	@NotBlank
	String cookieName,
	boolean cookieSecure
) {
}
