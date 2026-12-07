package com.bisontx.deporte.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "deportes",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_deporte_nombre", columnNames = "nombre")
	},
	indexes = {
		@Index(name = "idx_deporte_activo", columnList = "activo")
	}
)
public class Deporte extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 80)
	private String nombre;

	@Nullable
	@Column(name = "descripcion", length = 255)
	private String descripcion;

	@Nullable
	@Column(name = "imagen_ruta", length = 255)
	private String imagenRuta;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected Deporte() {
	}

	public Deporte(String nombre, @Nullable String descripcion, @Nullable String imagenRuta) {
		this.nombre = nombre.trim();
		this.descripcion = descripcion;
		this.imagenRuta = imagenRuta;
		this.activo = true;
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre.trim();
	}

	@Nullable
	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(@Nullable String descripcion) {
		this.descripcion = descripcion;
	}

	@Nullable
	public String getImagenRuta() {
		return imagenRuta;
	}

	public void setImagenRuta(@Nullable String imagenRuta) {
		this.imagenRuta = imagenRuta;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public long getVersion() {
		return version;
	}

}
