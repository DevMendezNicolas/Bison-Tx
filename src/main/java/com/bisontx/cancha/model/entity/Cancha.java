package com.bisontx.cancha.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "canchas",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_cancha_nombre", columnNames = "nombre")
	},
	indexes = {
		@Index(name = "idx_cancha_activo", columnList = "activo")
	}
)
public class Cancha extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 100)
	private String nombre;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "tipo_superficie", nullable = false, length = 30)
	private TipoSuperficie tipoSuperficie;

	@Column(name = "techada", nullable = false)
	private boolean techada = false;

	@Column(name = "iluminacion", nullable = false)
	private boolean iluminacion = false;

	@Column(name = "costo_iluminacion", nullable = false, precision = 10, scale = 2)
	private BigDecimal costoIluminacion = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

	@Nullable
	@Column(name = "observaciones", columnDefinition = "TEXT")
	private String observaciones;

	@Nullable
	@Column(name = "imagen_ruta", length = 255)
	private String imagenRuta;

	@Column(name = "activo", nullable = false)
	private boolean activo = true;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	@OneToMany(mappedBy = "cancha", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<CanchaDeporte> deportes = new ArrayList<>();

	@OneToMany(mappedBy = "cancha", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<HorarioCancha> horarios = new ArrayList<>();

	protected Cancha() {
	}

	public Cancha(
		String nombre,
		TipoSuperficie tipoSuperficie,
		boolean techada,
		boolean iluminacion,
		BigDecimal costoIluminacion,
		@Nullable String observaciones,
		@Nullable String imagenRuta
	) {
		this.nombre = nombre.trim();
		this.tipoSuperficie = tipoSuperficie;
		this.techada = techada;
		this.iluminacion = iluminacion;
		this.costoIluminacion = normalizarCostoIluminacion(iluminacion, costoIluminacion);
		this.observaciones = observaciones;
		this.imagenRuta = imagenRuta;
		this.activo = true;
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

	public TipoSuperficie getTipoSuperficie() {
		return tipoSuperficie;
	}

	public void setTipoSuperficie(TipoSuperficie tipoSuperficie) {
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
		if (!iluminacion) {
			this.costoIluminacion = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
	}

	public BigDecimal getCostoIluminacion() {
		return costoIluminacion;
	}

	public void setCostoIluminacion(@Nullable BigDecimal costoIluminacion) {
		this.costoIluminacion = normalizarCostoIluminacion(this.iluminacion, costoIluminacion);
	}

	private static BigDecimal normalizarCostoIluminacion(boolean iluminacion, @Nullable BigDecimal costo) {
		if (!iluminacion || costo == null || costo.compareTo(BigDecimal.ZERO) < 0) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		return costo.setScale(2, RoundingMode.HALF_UP);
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

	public boolean isActivo() {
		return activo;
	}

	public void setActivo(boolean activo) {
		this.activo = activo;
	}

	public long getVersion() {
		return version;
	}

	public List<CanchaDeporte> getDeportes() {
		return deportes;
	}

	public List<HorarioCancha> getHorarios() {
		return horarios;
	}

}
