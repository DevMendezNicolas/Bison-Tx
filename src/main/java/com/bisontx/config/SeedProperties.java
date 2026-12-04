package com.bisontx.config;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.seed.super-admin")
public record SeedProperties(
	@NotBlank(message = "SEED_ADMIN_EMAIL es obligatorio")
	@Email(message = "SEED_ADMIN_EMAIL debe tener formato de correo válido")
	String email,
	@NotBlank(message = "SEED_ADMIN_PASSWORD es obligatorio")
	String password,
	@NotBlank(message = "SEED_ADMIN_NOMBRE es obligatorio")
	String nombre
) {
}
