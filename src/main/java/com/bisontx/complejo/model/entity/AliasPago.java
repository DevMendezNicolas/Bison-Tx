package com.bisontx.complejo.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
import jakarta.persistence.Version;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "alias_pago",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_alias_pago_alias", columnNames = "alias"),
		@UniqueConstraint(name = "uk_alias_pago_cbu", columnNames = "cbu_cvu")
	},
	indexes = {
		@Index(name = "idx_alias_pago_complejo_activo", columnList = "complejo_id, activo")
	}
)
public class AliasPago extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "complejo_id", nullable = false, foreignKey = @ForeignKey(name = "fk_alias_pago_complejo"))
	private ConfiguracionComplejo complejo;

	@Column(name = "alias", nullable = false, length = 80)
	private String alias;

	@Nullable
	@Column(name = "cbu_cvu", length = 22)
	private String cbuCvu;

	@Column(name = "titular", nullable = false, length = 120)
	private String titular;

	@Column(name = "banco_billetera", nullable = false, length = 80)
	private String bancoBilletera;

	@Column(name = "es_principal", nullable = false)
	private boolean esPrincipal = false;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected AliasPago() {
	}

	public AliasPago(
		ConfiguracionComplejo complejo,
		String alias,
		@Nullable String cbuCvu,
		String titular,
		String bancoBilletera,
		boolean esPrincipal
	) {
		this.complejo = complejo;
		this.alias = alias.trim();
		this.cbuCvu = cbuCvu;
		this.titular = titular.trim();
		this.bancoBilletera = bancoBilletera.trim();
		this.esPrincipal = esPrincipal;
		this.activo = true;
	}

	public Long getId() {
		return id;
	}

	public ConfiguracionComplejo getComplejo() {
		return complejo;
	}

	public String getAlias() {
		return alias;
	}

	public void setAlias(String alias) {
		this.alias = alias.trim();
	}

	@Nullable
	public String getCbuCvu() {
		return cbuCvu;
	}

	public void setCbuCvu(@Nullable String cbuCvu) {
		this.cbuCvu = cbuCvu;
	}

	public String getTitular() {
		return titular;
	}

	public void setTitular(String titular) {
		this.titular = titular.trim();
	}

	public String getBancoBilletera() {
		return bancoBilletera;
	}

	public void setBancoBilletera(String bancoBilletera) {
		this.bancoBilletera = bancoBilletera.trim();
	}

	public boolean isEsPrincipal() {
		return esPrincipal;
	}

	public void setEsPrincipal(boolean esPrincipal) {
		this.esPrincipal = esPrincipal;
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
