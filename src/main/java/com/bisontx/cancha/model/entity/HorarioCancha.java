package com.bisontx.cancha.model.entity;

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
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.DayOfWeek;
import java.time.LocalTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "horarios_cancha",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_horario_cancha_dia", columnNames = { "cancha_id", "dia_semana" })
	}
)
public class HorarioCancha extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cancha_id", nullable = false, foreignKey = @ForeignKey(name = "fk_horario_cancha_cancha"))
	private Cancha cancha;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "dia_semana", nullable = false, length = 15)
	private DayOfWeek diaSemana;

	@Column(name = "cerrado", nullable = false)
	private boolean cerrado = false;

	@Nullable
	@Column(name = "hora_apertura")
	private LocalTime horaApertura;

	@Nullable
	@Column(name = "hora_cierre")
	private LocalTime horaCierre;

	protected HorarioCancha() {
	}

	public HorarioCancha(
		Cancha cancha,
		DayOfWeek diaSemana,
		boolean cerrado,
		@Nullable LocalTime horaApertura,
		@Nullable LocalTime horaCierre
	) {
		this.cancha = cancha;
		this.diaSemana = diaSemana;
		this.cerrado = cerrado;
		this.horaApertura = horaApertura;
		this.horaCierre = horaCierre;
	}

	public Long getId() {
		return id;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public DayOfWeek getDiaSemana() {
		return diaSemana;
	}

	public boolean isCerrado() {
		return cerrado;
	}

	public void setCerrado(boolean cerrado) {
		this.cerrado = cerrado;
	}

	@Nullable
	public LocalTime getHoraApertura() {
		return horaApertura;
	}

	public void setHoraApertura(@Nullable LocalTime horaApertura) {
		this.horaApertura = horaApertura;
	}

	@Nullable
	public LocalTime getHoraCierre() {
		return horaCierre;
	}

	public void setHoraCierre(@Nullable LocalTime horaCierre) {
		this.horaCierre = horaCierre;
	}

}
