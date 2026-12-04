package com.bisontx.cancha.model.dto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;

public class HorarioDiaFormItem {

	@Nullable
	private DayOfWeek diaSemana;

	private String diaEtiqueta = "";

	private boolean cerrado = false;

	@Nullable
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime horaApertura;

	@Nullable
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime horaCierre;

	public HorarioDiaFormItem() {
	}

	public HorarioDiaFormItem(
		@Nullable DayOfWeek diaSemana,
		String diaEtiqueta,
		boolean cerrado,
		@Nullable LocalTime horaApertura,
		@Nullable LocalTime horaCierre
	) {
		this.diaSemana = diaSemana;
		this.diaEtiqueta = diaEtiqueta;
		this.cerrado = cerrado;
		this.horaApertura = horaApertura;
		this.horaCierre = horaCierre;
	}

	@Nullable
	public DayOfWeek getDiaSemana() {
		return diaSemana;
	}

	public void setDiaSemana(@Nullable DayOfWeek diaSemana) {
		this.diaSemana = diaSemana;
	}

	public String getDiaEtiqueta() {
		return diaEtiqueta;
	}

	public void setDiaEtiqueta(@Nullable String diaEtiqueta) {
		this.diaEtiqueta = diaEtiqueta != null ? diaEtiqueta : "";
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
