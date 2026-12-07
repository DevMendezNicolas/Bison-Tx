package com.bisontx.turno.model.entity;

public enum EstadoTurno {
	RESERVADO("Reservado"),
	CONFIRMADO("Confirmado"),
	EN_CURSO("En curso"),
	COMPLETADO("Completado"),
	CANCELADO("Cancelado"),
	NO_SHOW("Ausente (No-Show)");

	private final String etiqueta;

	EstadoTurno(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}

	public boolean ocupaCancha() {
		return this != CANCELADO;
	}
}
