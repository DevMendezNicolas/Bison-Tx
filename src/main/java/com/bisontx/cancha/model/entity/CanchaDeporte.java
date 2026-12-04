package com.bisontx.cancha.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import com.bisontx.deporte.model.entity.Deporte;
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
import java.math.BigDecimal;

@Entity
@Table(
	name = "cancha_deporte",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_cancha_deporte", columnNames = { "cancha_id", "deporte_id" })
	},
	indexes = {
		@Index(name = "idx_cancha_deporte_activo", columnList = "cancha_id, activo")
	}
)
public class CanchaDeporte extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cancha_id", nullable = false, foreignKey = @ForeignKey(name = "fk_cancha_deporte_cancha"))
	private Cancha cancha;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "deporte_id", nullable = false, foreignKey = @ForeignKey(name = "fk_cancha_deporte_deporte"))
	private Deporte deporte;

	@Column(name = "duracion_turno_minutos", nullable = false)
	private int duracionTurnoMinutos;

	@Column(name = "precio_turno", nullable = false, precision = 10, scale = 2)
	private BigDecimal precioTurno;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected CanchaDeporte() {
	}

	public CanchaDeporte(
		Cancha cancha,
		Deporte deporte,
		int duracionTurnoMinutos,
		BigDecimal precioTurno
	) {
		this.cancha = cancha;
		this.deporte = deporte;
		this.duracionTurnoMinutos = duracionTurnoMinutos;
		this.precioTurno = precioTurno;
		this.activo = true;
	}

	public Long getId() {
		return id;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public Deporte getDeporte() {
		return deporte;
	}

	public int getDuracionTurnoMinutos() {
		return duracionTurnoMinutos;
	}

	public void setDuracionTurnoMinutos(int duracionTurnoMinutos) {
		this.duracionTurnoMinutos = duracionTurnoMinutos;
	}

	public BigDecimal getPrecioTurno() {
		return precioTurno;
	}

	public void setPrecioTurno(BigDecimal precioTurno) {
		this.precioTurno = precioTurno;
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
