package com.bisontx.turno.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TurnoExtenderSerieForm(
	@NotNull(message = "Indicá cuántas semanas querés extender")
	@Min(value = 1, message = "Debés extender al menos 1 semana")
	@Max(value = 24, message = "Podés extender hasta 24 semanas por vez")
	Integer cantidadSemanas
) {
}
