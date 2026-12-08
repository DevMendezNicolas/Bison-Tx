package com.bisontx.turno.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

public record PreviewDisponibilidadView(
	boolean completoParaEvaluar,
	boolean disponible,
	@Nullable String mensaje,
	@Nullable String deporteNombre,
	int duracionTotalMinutos,
	@Nullable LocalTime horaFinEstimada,
	boolean finalizaDiaSiguiente,
	boolean iniciaDiaSiguiente,
	@Nullable LocalDate fechaRealInicio,
	BigDecimal precioBase,
	BigDecimal montoIluminacion,
	BigDecimal precioTotal,
	BigDecimal porcentajeSenaSugerido,
	BigDecimal montoSenaSugerido,
	boolean esSerieSemanal,
	BigDecimal montoMaximoInicial,
	@Nullable String detalleSerie,
	@Nullable String advertenciaHorarioPasado
) {
}
