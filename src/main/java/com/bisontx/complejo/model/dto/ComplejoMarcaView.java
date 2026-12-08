package com.bisontx.complejo.model.dto;

import org.jspecify.annotations.Nullable;

public record ComplejoMarcaView(
	String nombre,
	@Nullable String logoRuta
) {
}
