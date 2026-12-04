package com.bisontx.cancha.model.dto;

import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public class CanchaDeporteFormItem {

	@Nullable
	private Long deporteId;

	private String deporteNombre = "";

	private boolean habilitado = false;

	@Nullable
	private Integer duracionTurnoMinutos = 60;

	@Nullable
	private BigDecimal precioTurno;

	public CanchaDeporteFormItem() {
	}

	public CanchaDeporteFormItem(
		@Nullable Long deporteId,
		String deporteNombre,
		boolean habilitado,
		@Nullable Integer duracionTurnoMinutos,
		@Nullable BigDecimal precioTurno
	) {
		this.deporteId = deporteId;
		this.deporteNombre = deporteNombre;
		this.habilitado = habilitado;
		this.duracionTurnoMinutos = duracionTurnoMinutos;
		this.precioTurno = precioTurno;
	}

	@Nullable
	public Long getDeporteId() {
		return deporteId;
	}

	public void setDeporteId(@Nullable Long deporteId) {
		this.deporteId = deporteId;
	}

	public String getDeporteNombre() {
		return deporteNombre;
	}

	public void setDeporteNombre(@Nullable String deporteNombre) {
		this.deporteNombre = deporteNombre != null ? deporteNombre : "";
	}

	public boolean isHabilitado() {
		return habilitado;
	}

	public void setHabilitado(boolean habilitado) {
		this.habilitado = habilitado;
	}

	@Nullable
	public Integer getDuracionTurnoMinutos() {
		return duracionTurnoMinutos;
	}

	public void setDuracionTurnoMinutos(@Nullable Integer duracionTurnoMinutos) {
		this.duracionTurnoMinutos = duracionTurnoMinutos;
	}

	@Nullable
	public BigDecimal getPrecioTurno() {
		return precioTurno;
	}

	public void setPrecioTurno(@Nullable BigDecimal precioTurno) {
		this.precioTurno = precioTurno;
	}

}
