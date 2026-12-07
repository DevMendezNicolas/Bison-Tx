package com.bisontx.cancha.model.dto;

import java.math.BigDecimal;

public record CanchaDeporteResumenView(
	Long deporteId,
	String deporteNombre,
	int duracionTurnoMinutos,
	BigDecimal precioTurno
) {
}
