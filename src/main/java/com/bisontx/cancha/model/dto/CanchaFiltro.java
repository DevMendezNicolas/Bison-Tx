package com.bisontx.cancha.model.dto;

import org.jspecify.annotations.Nullable;

public record CanchaFiltro(
	@Nullable String texto,
	@Nullable Long deporteId,
	@Nullable Boolean soloActivas
) {
}
