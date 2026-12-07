package com.bisontx.turno.model.entity;

public enum EstadoPago {
	PENDIENTE("Pendiente"),
	SENADO("Señado"),
	PAGADO("Pagado"),
	REEMBOLSADO("Reembolsado");

	private final String etiqueta;

	EstadoPago(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}
}
