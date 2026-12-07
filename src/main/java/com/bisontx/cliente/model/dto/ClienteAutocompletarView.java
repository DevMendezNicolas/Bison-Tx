package com.bisontx.cliente.model.dto;

import org.jspecify.annotations.Nullable;

public record ClienteAutocompletarView(
	Long id,
	String nombre,
	String apellido,
	String nombreCompleto,
	String telefono,
	@Nullable String email,
	@Nullable String dni,
	boolean activo
) {
}
