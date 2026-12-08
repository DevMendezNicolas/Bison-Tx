package com.bisontx.turno.model.dto;

import java.math.BigDecimal;

public record DeporteCanchaOpcionView(
	Long deporteId,
	String deporteNombre,
	int duracionTurnoMinutos,
	BigDecimal precioTurno,
	boolean activoEnCancha
) {
}
