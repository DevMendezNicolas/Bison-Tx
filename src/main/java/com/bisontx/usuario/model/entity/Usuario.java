package com.bisontx.usuario.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "usuarios",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_usuario_email", columnNames = "email"),
		@UniqueConstraint(name = "uk_usuario_documento", columnNames = "documento")
	},
	indexes = {
		@Index(name = "idx_usuario_activo_rol", columnList = "activo, rol")
	}
)
public class Usuario extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 100)
	private String nombre;

	@Column(name = "email", nullable = false, length = 120)
	private String email;

	@Nullable
	@Column(name = "documento", length = 20)
	private String documento;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "rol", nullable = false, length = 20)
	private RolUsuario rol;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Column(name = "token_version", nullable = false)
	private long tokenVersion = 1L;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected Usuario() {
	}

	public Usuario(String nombre, String email, @Nullable String documento, String passwordHash, RolUsuario rol) {
		this.nombre = nombre;
		this.email = email.trim().toLowerCase();
		this.documento = documento;
		this.passwordHash = passwordHash;
		this.rol = rol;
		this.activo = true;
		this.tokenVersion = 1L;
	}

	public Long getId() {
		return id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email.trim().toLowerCase();
	}

	@Nullable
	public String getDocumento() {
		return documento;
	}

	public void setDocumento(@Nullable String documento) {
		this.documento = documento;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public RolUsuario getRol() {
		return rol;
	}

	public void setRol(RolUsuario rol) {
		this.rol = rol;
	}

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public long getTokenVersion() {
		return tokenVersion;
	}

	public void incrementarTokenVersion() {
		this.tokenVersion++;
	}

	public long getVersion() {
		return version;
	}

}
