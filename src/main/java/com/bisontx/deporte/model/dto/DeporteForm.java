package com.bisontx.deporte.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record DeporteForm(
	@Nullable
	Long id,

	@NotBlank(message = "El nombre del deporte es obligatorio")
	@Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
	String nombre,

	@Nullable
	@Size(max = 255, message = "La descripción no puede superar los 255 caracteres")
	String descripcion,

	@Nullable
	@Size(max = 255, message = "La ruta de imagen no puede superar los 255 caracteres")
	String imagenRuta
) {

	public static DeporteForm vacio() {
		return new DeporteForm(null, "", null, null);
	}

}
