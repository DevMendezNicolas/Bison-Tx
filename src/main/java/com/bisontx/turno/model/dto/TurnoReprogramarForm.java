package com.bisontx.turno.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;

public record TurnoReprogramarForm(
	@NotNull(message = "La fecha es obligatoria")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	LocalDate fechaOperativa,

	@NotNull(message = "El horario de inicio es obligatorio")
	@DateTimeFormat(pattern = "HH:mm")
	LocalTime horaInicio,

	@NotNull(message = "Seleccioná un deporte")
	Long deporteId,

	@Min(value = 1, message = "Mínimo 1 bloque")
	@Max(value = 3, message = "Máximo 3 bloques")
	int bloquesConsecutivos,

	@Nullable
	Boolean conIluminacion,

	@Nullable
	Boolean aplicarAFuturosSerie,

	@Nullable
	@Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
	String observaciones
) {

	public TurnoReprogramarForm {
		conIluminacion = Boolean.TRUE.equals(conIluminacion);
		aplicarAFuturosSerie = Boolean.TRUE.equals(aplicarAFuturosSerie);
	}

	public boolean conIluminacionActiva() {
		return Boolean.TRUE.equals(conIluminacion);
	}

	public boolean aplicarAFuturosActivo() {
		return Boolean.TRUE.equals(aplicarAFuturosSerie);
	}

}
