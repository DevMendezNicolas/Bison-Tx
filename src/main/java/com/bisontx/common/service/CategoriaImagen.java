package com.bisontx.common.service;

public enum CategoriaImagen {

	CANCHAS("canchas"),
	DEPORTES("deportes"),
	COMPLEJO("complejo");

	private final String carpeta;

	CategoriaImagen(String carpeta) {
		this.carpeta = carpeta;
	}

	public String getCarpeta() {
		return carpeta;
	}

}
