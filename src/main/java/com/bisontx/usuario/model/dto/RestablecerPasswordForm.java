package com.bisontx.usuario.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RestablecerPasswordForm(
	@NotBlank(message = "El token de recuperación es obligatorio")
	String token,
	@NotBlank(message = "Ingresá la nueva contraseña")
	@Size(min = 8, max = 72, message = "La nueva contraseña debe tener entre 8 y 72 caracteres")
	String nuevaPassword,
	@NotBlank(message = "Confirmá la nueva contraseña")
	String confirmacionPassword
) {
	public static RestablecerPasswordForm conToken(String token) {
		return new RestablecerPasswordForm(token, "", "");
	}
}
