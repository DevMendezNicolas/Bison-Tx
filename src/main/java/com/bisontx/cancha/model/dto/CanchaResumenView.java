package com.bisontx.cancha.model.dto;

import java.math.BigDecimal;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record CanchaResumenView(
	Long id,
	String nombre,
	String tipoSuperficieEtiqueta,
	boolean techada,
	boolean iluminacion,
	BigDecimal costoIluminacion,
	@Nullable String observaciones,
	@Nullable String imagenRuta,
	boolean activo,
	List<CanchaDeporteResumenView> deportes,
	String resumenHorario
) {
}
