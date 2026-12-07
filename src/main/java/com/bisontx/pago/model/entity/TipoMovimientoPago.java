package com.bisontx.pago.model.entity;

public enum TipoMovimientoPago {
	INGRESO("Ingreso"),
	EGRESO("Egreso / Reembolso");

	private final String etiqueta;

	TipoMovimientoPago(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}
}
