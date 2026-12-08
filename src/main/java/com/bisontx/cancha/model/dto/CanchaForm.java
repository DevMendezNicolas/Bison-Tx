package com.bisontx.cancha.model.dto;

import com.bisontx.cancha.model.entity.ModoHorarioCancha;
import com.bisontx.cancha.model.entity.TipoSuperficie;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;

public class CanchaForm {

	@Nullable
	private Long id;

	@NotBlank(message = "El nombre de la cancha es obligatorio")
	@Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
	private String nombre = "";

	@Nullable
	@NotNull(message = "Seleccioná el tipo de superficie")
	private TipoSuperficie tipoSuperficie = TipoSuperficie.CESPED_SINTETICO;

	private boolean techada = false;

	private boolean iluminacion = false;

	@Nullable
	@DecimalMin(value = "0.00", message = "El costo de iluminación no puede ser negativo")
	private BigDecimal costoIluminacion = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

	@Nullable
	@Size(max = 2000, message = "Las observaciones no pueden superar los 2000 caracteres")
	private String observaciones;

	@Nullable
	@Size(max = 255, message = "La ruta de la imagen no puede superar los 255 caracteres")
	private String imagenRuta;

	private boolean quitarImagen = false;

	@Nullable
	@NotNull(message = "Seleccioná el modo de horario")
	private ModoHorarioCancha modoHorario = ModoHorarioCancha.GENERAL;

	@Nullable
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime horaAperturaGeneral = LocalTime.of(9, 0);

	@Nullable
	@DateTimeFormat(pattern = "HH:mm")
	private LocalTime horaCierreGeneral = LocalTime.of(23, 0);

	private List<HorarioDiaFormItem> horariosPorDia = new ArrayList<>();

	private List<CanchaDeporteFormItem> deportes = new ArrayList<>();

	public CanchaForm() {
	}

	@Nullable
	public Long getId() {
		return id;
	}

	public void setId(@Nullable Long id) {
		this.id = id;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(@Nullable String nombre) {
		this.nombre = nombre != null ? nombre : "";
	}

	@Nullable
	public TipoSuperficie getTipoSuperficie() {
		return tipoSuperficie;
	}

	public void setTipoSuperficie(@Nullable TipoSuperficie tipoSuperficie) {
		this.tipoSuperficie = tipoSuperficie;
	}

	public boolean isTechada() {
		return techada;
	}

	public void setTechada(boolean techada) {
		this.techada = techada;
	}

	public boolean isIluminacion() {
		return iluminacion;
	}

	public void setIluminacion(boolean iluminacion) {
		this.iluminacion = iluminacion;
	}

	@Nullable
	public BigDecimal getCostoIluminacion() {
		return costoIluminacion;
	}

	public void setCostoIluminacion(@Nullable BigDecimal costoIluminacion) {
		this.costoIluminacion = costoIluminacion;
	}

	@Nullable
	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(@Nullable String observaciones) {
		this.observaciones = observaciones;
	}

	@Nullable
	public String getImagenRuta() {
		return imagenRuta;
	}

	public void setImagenRuta(@Nullable String imagenRuta) {
		this.imagenRuta = imagenRuta;
	}

	public boolean isQuitarImagen() {
		return quitarImagen;
	}

	public void setQuitarImagen(boolean quitarImagen) {
		this.quitarImagen = quitarImagen;
	}

	@Nullable
	public ModoHorarioCancha getModoHorario() {
		return modoHorario;
	}

	public void setModoHorario(@Nullable ModoHorarioCancha modoHorario) {
		this.modoHorario = modoHorario;
	}

	@Nullable
	public LocalTime getHoraAperturaGeneral() {
		return horaAperturaGeneral;
	}

	public void setHoraAperturaGeneral(@Nullable LocalTime horaAperturaGeneral) {
		this.horaAperturaGeneral = horaAperturaGeneral;
	}

	@Nullable
	public LocalTime getHoraCierreGeneral() {
		return horaCierreGeneral;
	}

	public void setHoraCierreGeneral(@Nullable LocalTime horaCierreGeneral) {
		this.horaCierreGeneral = horaCierreGeneral;
	}

	public List<HorarioDiaFormItem> getHorariosPorDia() {
		return horariosPorDia;
	}

	public void setHorariosPorDia(@Nullable List<HorarioDiaFormItem> horariosPorDia) {
		this.horariosPorDia = horariosPorDia != null ? horariosPorDia : new ArrayList<>();
	}

	public List<CanchaDeporteFormItem> getDeportes() {
		return deportes;
	}

	public void setDeportes(@Nullable List<CanchaDeporteFormItem> deportes) {
		this.deportes = deportes != null ? deportes : new ArrayList<>();
	}

}
