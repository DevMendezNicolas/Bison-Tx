package com.bisontx.turno.model.dto;

import java.time.LocalTime;

public record ColumnaHorarioView(
	LocalTime hora,
	String etiqueta,
	boolean diaSiguiente,
	boolean esHoraEnPunto
) {
}
