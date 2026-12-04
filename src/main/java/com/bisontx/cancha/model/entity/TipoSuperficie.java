package com.bisontx.cancha.model.entity;

public enum TipoSuperficie {

	CESPED_SINTETICO("Césped sintético"),
	CESPED_NATURAL("Césped natural"),
	BLINDEX("Blindex / Pádel"),
	POLVO_LADRILLO("Polvo de ladrillo"),
	PARQUET("Parquet"),
	CEMENTO("Cemento"),
	ARENA("Arena"),
	PILETA("Pileta"),
	OTRA("Otra");

	private final String etiqueta;

	TipoSuperficie(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}

}
