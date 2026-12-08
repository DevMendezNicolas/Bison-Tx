package com.bisontx.cliente.model.dto;

import org.jspecify.annotations.Nullable;

public record ClienteDatosReserva(
	@Nullable Long clienteId,
	@Nullable String nombre,
	@Nullable String apellido,
	@Nullable String telefono,
	@Nullable String email,
	@Nullable String dni
) {
}
