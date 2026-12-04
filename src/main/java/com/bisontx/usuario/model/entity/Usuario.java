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
import java.time.LocalDateTime;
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

	@Column(name = "apellido", nullable = false, length = 100)
	private String apellido = "";

	@Column(name = "email", nullable = false, length = 120)
	private String email;

	@Nullable
	@Column(name = "documento", length = 20)
	private String documento;

	@Nullable
	@Column(name = "telefono", length = 30)
	private String telefono;

	@Column(name = "password_hash", nullable = false, length = 100)
	private String passwordHash;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "rol", nullable = false, length = 20)
	private RolUsuario rol;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Column(name = "debe_cambiar_password", nullable = false)
	private boolean debeCambiarPassword = false;

	@Column(name = "token_version", nullable = false)
	private long tokenVersion = 1L;

	@Nullable
	@Column(name = "ultimo_acceso")
	private LocalDateTime ultimoAcceso;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected Usuario() {
	}

	public Usuario(
		String nombre,
		String apellido,
		String email,
		@Nullable String documento,
		@Nullable String telefono,
		String passwordHash,
		RolUsuario rol,
		boolean debeCambiarPassword
	) {
		this.nombre = nombre;
		this.apellido = apellido;
		this.email = email.trim().toLowerCase();
		this.documento = documento;
		this.telefono = telefono;
		this.passwordHash = passwordHash;
		this.rol = rol;
		this.activo = true;
		this.debeCambiarPassword = debeCambiarPassword;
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

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public String getNombreCompleto() {
		if (apellido == null || apellido.isBlank()) {
			return nombre;
		}
		return nombre + " " + apellido;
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

	@Nullable
	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(@Nullable String telefono) {
		this.telefono = telefono;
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

	public boolean isDebeCambiarPassword() {
		return debeCambiarPassword;
	}

	public void setDebeCambiarPassword(boolean debeCambiarPassword) {
		this.debeCambiarPassword = debeCambiarPassword;
	}

	public long getTokenVersion() {
		return tokenVersion;
	}

	public void incrementarTokenVersion() {
		this.tokenVersion++;
	}

	@Nullable
	public LocalDateTime getUltimoAcceso() {
		return ultimoAcceso;
	}

	public void setUltimoAcceso(@Nullable LocalDateTime ultimoAcceso) {
		this.ultimoAcceso = ultimoAcceso;
	}

	public long getVersion() {
		return version;
	}

}
