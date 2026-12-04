package com.bisontx.usuario.model.entity;

public enum RolUsuario {
	SUPER_ADMIN("Super Administrador"),
	ENCARGADO("Encargado"),
	RECEPCIONISTA("Recepcionista");

	private final String etiqueta;

	RolUsuario(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	public String getEtiqueta() {
		return etiqueta;
	}
}
