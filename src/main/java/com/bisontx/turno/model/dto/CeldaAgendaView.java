package com.bisontx.turno.model.dto;

import com.bisontx.turno.model.entity.EstadoPago;
import com.bisontx.turno.model.entity.EstadoTurno;
import java.math.BigDecimal;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;

public record CeldaAgendaView(
	String tipo,
	int colspan,
	@Nullable LocalTime horaSlot,
	@Nullable String horaSlotEtiqueta,
	boolean pasado,
	boolean enCurso,
	@Nullable Long turnoId,
	@Nullable String clienteNombre,
	@Nullable String deporteNombre,
	@Nullable String rangoHorario,
	@Nullable EstadoTurno estadoTurno,
	@Nullable String estadoVisualEtiqueta,
	boolean finalizado,
	@Nullable EstadoPago estadoPago,
	@Nullable BigDecimal saldoPendiente,
	boolean conIluminacion,
	boolean esSemanal,
	boolean esUltimaFechaSerie,
	@Nullable Integer ordenSerie,
	@Nullable Integer totalSerie,
	int activosSerie
) {

	public static CeldaAgendaView libre(LocalTime horaSlot, String etiqueta, boolean pasado, boolean enCurso) {
		return new CeldaAgendaView(
			"LIBRE", 1, horaSlot, etiqueta, pasado, enCurso,
			null, null, null, null, null, null, false, null, null,
			false, false, false, null, null, 0
		);
	}

	public static CeldaAgendaView fueraHorario(LocalTime horaSlot, String etiqueta) {
		return new CeldaAgendaView(
			"FUERA_HORARIO", 1, horaSlot, etiqueta, false, false,
			null, null, null, null, null, null, false, null, null,
			false, false, false, null, null, 0
		);
	}

	public static CeldaAgendaView cerrado(int totalColumnas) {
		return new CeldaAgendaView(
			"CERRADO", Math.max(totalColumnas, 1), null, null, false, false,
			null, null, null, null, null, null, false, null, null,
			false, false, false, null, null, 0
		);
	}

	public static CeldaAgendaView ocupado(
		int colspan,
		Long turnoId,
		String clienteNombre,
		String deporteNombre,
		String rangoHorario,
		EstadoTurno estadoTurno,
		String estadoVisualEtiqueta,
		boolean finalizado,
		EstadoPago estadoPago,
		BigDecimal saldoPendiente,
		boolean conIluminacion,
		boolean esSemanal,
		boolean esUltimaFechaSerie,
		@Nullable Integer ordenSerie,
		@Nullable Integer totalSerie,
		int activosSerie
	) {
		return new CeldaAgendaView(
			"OCUPADO", colspan, null, null, finalizado, false,
			turnoId, clienteNombre, deporteNombre, rangoHorario,
			estadoTurno, estadoVisualEtiqueta, finalizado, estadoPago, saldoPendiente,
			conIluminacion, esSemanal, esUltimaFechaSerie, ordenSerie, totalSerie, activosSerie
		);
	}

}
