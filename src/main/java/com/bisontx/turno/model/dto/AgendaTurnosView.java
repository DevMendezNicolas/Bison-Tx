package com.bisontx.turno.model.dto;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record AgendaTurnosView(
	List<CanchaSelectorView> canchasHabilitadas,
	@Nullable CanchaSelectorView canchaSeleccionada,
	LocalDate fechaInicio,
	LocalDate fechaFin,
	LocalDate fechaAnteriorCiclo,
	LocalDate fechaSiguienteCiclo,
	LocalDate fechaHoy,
	boolean puedeReservarEnPasado,
	List<DeporteCanchaOpcionView> deportesCancha,
	List<ColumnaHorarioView> columnasHorario,
	List<FilaDiaAgendaView> filasDias
) {
}
