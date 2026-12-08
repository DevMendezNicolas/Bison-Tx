package com.bisontx.turno.model.dto;

import java.math.BigDecimal;

public record CanchaSelectorView(
	Long id,
	String nombre,
	String tipoSuperficieEtiqueta,
	boolean techada,
	boolean iluminacion,
	BigDecimal costoIluminacion
) {
}
