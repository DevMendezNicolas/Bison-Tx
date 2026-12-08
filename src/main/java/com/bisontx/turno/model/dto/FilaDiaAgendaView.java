package com.bisontx.turno.model.dto;

import java.time.LocalDate;
import java.util.List;

public record FilaDiaAgendaView(
	LocalDate fechaOperativa,
	String diaSemanaEtiqueta,
	String fechaCorta,
	boolean esHoy,
	boolean cerrado,
	String resumenHorarioDia,
	int cantidadTurnosDia,
	List<CeldaAgendaView> celdas
) {
}
