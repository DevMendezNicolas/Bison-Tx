package com.bisontx.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.seed")
public record SeedProperties(
	@Valid
	@NotNull(message = "La configuración app.seed.super-admin es obligatoria")
	SuperAdminSeed superAdmin,

	@Nullable
	UsuarioOpcionalSeed encargado,

	@Nullable
	UsuarioOpcionalSeed recepcionista
) {

	public record SuperAdminSeed(
		@NotBlank(message = "SEED_ADMIN_EMAIL es obligatorio")
		@Email(message = "SEED_ADMIN_EMAIL debe tener formato de correo válido")
		String email,
		@NotBlank(message = "SEED_ADMIN_PASSWORD es obligatorio")
		String password,
		@NotBlank(message = "SEED_ADMIN_NOMBRE es obligatorio")
		String nombre
	) {
	}

	public record UsuarioOpcionalSeed(
		@Nullable String email,
		@Nullable String password,
		@Nullable String nombre
	) {
		public boolean estaConfigurado() {
			return email != null && !email.isBlank() && password != null && !password.isBlank();
		}
	}

}
