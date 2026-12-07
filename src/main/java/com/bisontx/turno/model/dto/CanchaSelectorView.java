package com.bisontx.turno.model.dto;

public record CanchaSelectorView(
	Long id,
	String nombre,
	String tipoSuperficieEtiqueta,
	boolean techada,
	boolean iluminacion
) {
}
