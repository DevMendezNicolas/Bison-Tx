package com.bisontx.usuario.model.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record MiPerfilForm(
	@NotBlank(message = "El nombre es obligatorio")
	@Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
	String nombre,

	@Nullable
	@Size(max = 100, message = "El apellido no puede superar los 100 caracteres")
	String apellido,

	@NotBlank(message = "El correo electrónico es obligatorio")
	@Email(message = "El correo electrónico no tiene un formato válido")
	@Size(max = 120, message = "El correo no puede superar los 120 caracteres")
	String email,

	@Nullable
	@Size(max = 20, message = "El documento no puede superar los 20 caracteres")
	String documento,

	@Nullable
	@Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
	String telefono,

	@Nullable
	String passwordActual
) {
}
