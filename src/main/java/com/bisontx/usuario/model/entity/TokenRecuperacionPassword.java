package com.bisontx.usuario.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "tokens_recuperacion_password",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_token_reset_hash", columnNames = "token_hash")
	},
	indexes = {
		@Index(name = "idx_token_reset_usuario_estado", columnList = "usuario_id, usado_en, expira_en")
	}
)
public class TokenRecuperacionPassword extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false, foreignKey = @ForeignKey(name = "fk_token_reset_usuario"))
	private Usuario usuario;

	@Column(name = "token_hash", nullable = false, length = 64)
	private String tokenHash;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "tipo", nullable = false, length = 25)
	private TipoTokenRecuperacion tipo;

	@Column(name = "expira_en", nullable = false)
	private LocalDateTime expiraEn;

	@Nullable
	@Column(name = "usado_en")
	private LocalDateTime usadoEn;

	@Nullable
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "creado_por_usuario_id", foreignKey = @ForeignKey(name = "fk_token_reset_creado_por"))
	private Usuario creadoPorUsuario;

	protected TokenRecuperacionPassword() {
	}

	public TokenRecuperacionPassword(
		Usuario usuario,
		String tokenHash,
		TipoTokenRecuperacion tipo,
		LocalDateTime expiraEn,
		@Nullable Usuario creadoPorUsuario
	) {
		this.usuario = usuario;
		this.tokenHash = tokenHash;
		this.tipo = tipo;
		this.expiraEn = expiraEn;
		this.creadoPorUsuario = creadoPorUsuario;
	}

	public Long getId() {
		return id;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	public String getTokenHash() {
		return tokenHash;
	}

	public TipoTokenRecuperacion getTipo() {
		return tipo;
	}

	public LocalDateTime getExpiraEn() {
		return expiraEn;
	}

	@Nullable
	public LocalDateTime getUsadoEn() {
		return usadoEn;
	}

	public void marcarUsado(LocalDateTime fechaUso) {
		this.usadoEn = fechaUso;
	}

	@Nullable
	public Usuario getCreadoPorUsuario() {
		return creadoPorUsuario;
	}

	public boolean estaVigente(LocalDateTime ahora) {
		return usadoEn == null && expiraEn.isAfter(ahora);
	}

}
