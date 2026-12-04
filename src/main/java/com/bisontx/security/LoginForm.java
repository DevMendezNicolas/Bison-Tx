package com.bisontx.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginForm(
	@NotBlank(message = "Ingresá tu correo electrónico")
	@Email(message = "El correo electrónico no tiene un formato válido")
	String email,
	@NotBlank(message = "Ingresá tu contraseña")
	String password,
	boolean recordarme
) {
	public static LoginForm vacio() {
		return new LoginForm("", "", false);
	}
}
