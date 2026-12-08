package com.bisontx.turno.model.dto;

import com.bisontx.pago.model.entity.MedioPago;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;

public record TurnoReservaForm(
	@NotNull(message = "Debés seleccionar una cancha habilitada")
	Long canchaId,

	@NotNull(message = "La fecha del turno es obligatoria")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	LocalDate fechaOperativa,

	@Nullable
	@DateTimeFormat(pattern = "HH:mm")
	LocalTime horaInicio,

	@Nullable
	@NotNull(message = "Debés seleccionar un deporte habilitado")
	Long deporteId,

	@Min(value = 1, message = "La cantidad mínima es 1 bloque")
	@Max(value = 3, message = "Máximo 3 bloques consecutivos por reserva")
	int bloquesConsecutivos,

	@Nullable
	Boolean conIluminacion,

	@Nullable
	Boolean esSemanal,

	@Nullable
	@Min(value = 2, message = "Una serie semanal debe tener al menos 2 semanas")
	@Max(value = 24, message = "Podés generar hasta 24 semanas por serie")
	Integer cantidadSemanas,

	@Nullable
	Long clienteId,

	@Nullable
	@Size(max = 80, message = "El nombre no puede superar los 80 caracteres")
	String clienteNombre,

	@Nullable
	@Size(max = 80, message = "El apellido no puede superar los 80 caracteres")
	String clienteApellido,

	@Nullable
	@Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
	String clienteTelefono,

	@Nullable
	@Size(max = 120, message = "El correo no puede superar los 120 caracteres")
	String clienteEmail,

	@Nullable
	@Size(max = 20, message = "El DNI no puede superar los 20 caracteres")
	String clienteDni,

	@Nullable
	String modalidadPago,

	@Nullable
	BigDecimal montoInicial,

	@Nullable
	MedioPago medioPago,

	@Nullable
	Long aliasPagoId,

	@Nullable
	@Size(max = 500, message = "Las observaciones no pueden superar los 500 caracteres")
	String observaciones
) {

	public TurnoReservaForm {
		conIluminacion = Boolean.TRUE.equals(conIluminacion);
		esSemanal = Boolean.TRUE.equals(esSemanal);
	}

	public boolean conIluminacionActiva() {
		return Boolean.TRUE.equals(conIluminacion);
	}

	public boolean esSemanalActivo() {
		return Boolean.TRUE.equals(esSemanal);
	}

	public static TurnoReservaForm inicial(
		Long canchaId,
		LocalDate fechaOperativa,
		@Nullable LocalTime horaInicio,
		@Nullable Long deporteIdDefault,
		@Nullable Long aliasPrincipalId
	) {
		return new TurnoReservaForm(
			canchaId,
			fechaOperativa,
			horaInicio,
			deporteIdDefault,
			1,
			false,
			false,
			4,
			null,
			"",
			"",
			"",
			null,
			null,
			"SIN_PAGO",
			null,
			MedioPago.EFECTIVO,
			aliasPrincipalId,
			null
		);
	}

}
