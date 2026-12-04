package com.bisontx.complejo.model.dto;

import org.jspecify.annotations.Nullable;

public record AliasPagoView(
	Long id,
	String alias,
	@Nullable String cbuCvu,
	String titular,
	String bancoBilletera,
	boolean esPrincipal,
	boolean activo
) {
}
