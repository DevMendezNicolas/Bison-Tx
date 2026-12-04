package com.bisontx.cancha.model.dto;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record CanchaResumenView(
	Long id,
	String nombre,
	String tipoSuperficieEtiqueta,
	boolean techada,
	boolean iluminacion,
	@Nullable String observaciones,
	@Nullable String imagenRuta,
	boolean activo,
	List<CanchaDeporteResumenView> deportes,
	String resumenHorario
) {
}
