package com.bisontx.deporte.model.dto;

import org.jspecify.annotations.Nullable;

public record DeporteSugeridoView(
	String codigo,
	String nombre,
	String descripcion,
	@Nullable String imagenRuta
) {
}
