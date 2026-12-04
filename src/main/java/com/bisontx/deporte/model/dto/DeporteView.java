package com.bisontx.deporte.model.dto;

import org.jspecify.annotations.Nullable;

public record DeporteView(
	Long id,
	String nombre,
	@Nullable String descripcion,
	@Nullable String imagenRuta,
	boolean activo,
	long cantidadCanchasActivas
) {
}
