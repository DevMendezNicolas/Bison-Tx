package com.bisontx.complejo.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record AliasPagoForm(
	@Nullable
	Long id,

	@NotBlank(message = "El alias bancario es obligatorio")
	@Size(max = 80, message = "El alias no puede superar los 80 caracteres")
	String alias,

	@Nullable
	@Size(max = 22, message = "El CBU/CVU no puede superar los 22 caracteres")
	String cbuCvu,

	@NotBlank(message = "El titular de la cuenta es obligatorio")
	@Size(max = 120, message = "El titular no puede superar los 120 caracteres")
	String titular,

	@NotBlank(message = "El banco o billetera es obligatorio")
	@Size(max = 80, message = "El banco o billetera no puede superar los 80 caracteres")
	String bancoBilletera,

	boolean esPrincipal
) {
	public static AliasPagoForm vacio() {
		return new AliasPagoForm(null, "", "", "", "", false);
	}
}
