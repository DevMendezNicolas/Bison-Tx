package com.bisontx.pago.model.entity;

public enum MedioPago {
	EFECTIVO("Efectivo"),
	TRANSFERENCIA("Transferencia"),
	TARJETA("Tarjeta"),
	QR("QR");

	private final String etiqueta;

	MedioPago(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}
}
