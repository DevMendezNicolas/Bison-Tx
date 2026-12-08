package com.bisontx.cliente.model.entity;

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
	name = "clientes",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_cliente_telefono_normalizado", columnNames = "telefono_normalizado"),
		@UniqueConstraint(name = "uk_cliente_dni", columnNames = "dni")
	},
	indexes = {
		@Index(name = "idx_cliente_activo", columnList = "activo"),
		@Index(name = "idx_cliente_apellido_nombre", columnList = "apellido, nombre")
	}
)
public class Cliente extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 80)
	private String nombre;

	@Column(name = "apellido", nullable = false, length = 80)
	private String apellido;

	@Column(name = "telefono", nullable = false, length = 30)
	private String telefono;

	@Column(name = "telefono_normalizado", nullable = false, length = 30)
	private String telefonoNormalizado;

	@Nullable
	@Column(name = "email", length = 120)
	private String email;

	@Nullable
	@Column(name = "dni", length = 20)
	private String dni;

	@Nullable
	@Column(name = "observaciones", columnDefinition = "TEXT")
	private String observaciones;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected Cliente() {
	}

	public Cliente(
		String nombre,
		String apellido,
		String telefono,
		@Nullable String email,
		@Nullable String dni,
		@Nullable String observaciones
	) {
		this.nombre = nombre.trim();
		this.apellido = apellido.trim();
		this.telefono = telefono.trim();
		this.telefonoNormalizado = normalizarTelefono(telefono);
		this.email = normalizarOpcional(email);
		this.dni = normalizarDni(dni);
		this.observaciones = normalizarOpcional(observaciones);
		this.activo = true;
	}

	public static String normalizarTelefono(@Nullable String telefono) {
		if (telefono == null) {
			return "";
		}
		return telefono.replaceAll("\\D+", "");
	}

	@Nullable
	public static String normalizarDni(@Nullable String dni) {
		if (dni == null) {
			return null;
		}
		String limpio = dni.replaceAll("[^0-9A-Za-z]", "").trim().toUpperCase();
		return limpio.isEmpty() ? null : limpio;
	}

	@Nullable
	private static String normalizarOpcional(@Nullable String valor) {
		if (valor == null) {
			return null;
		}
		String limpio = valor.trim();
		return limpio.isEmpty() ? null : limpio;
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

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido.trim();
	}

	public String getNombreCompleto() {
		return (nombre + " " + apellido).trim();
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono.trim();
		this.telefonoNormalizado = normalizarTelefono(telefono);
	}

	public String getTelefonoNormalizado() {
		return telefonoNormalizado;
	}

	@Nullable
	public String getEmail() {
		return email;
	}

	public void setEmail(@Nullable String email) {
		this.email = normalizarOpcional(email);
	}

	@Nullable
	public String getDni() {
		return dni;
	}

	public void setDni(@Nullable String dni) {
		this.dni = normalizarDni(dni);
	}

	@Nullable
	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(@Nullable String observaciones) {
		this.observaciones = normalizarOpcional(observaciones);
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
