package com.bisontx.complejo.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "configuracion_complejo",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_complejo_cuit", columnNames = "cuit")
	}
)
public class ConfiguracionComplejo extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "nombre", nullable = false, length = 120)
	private String nombre;

	@Nullable
	@Column(name = "razon_social", length = 150)
	private String razonSocial;

	@Nullable
	@Column(name = "cuit", length = 20)
	private String cuit;

	@Column(name = "direccion", nullable = false, length = 200)
	private String direccion;

	@Column(name = "telefono", nullable = false, length = 30)
	private String telefono;

	@Nullable
	@Column(name = "email_contacto", length = 120)
	private String emailContacto;

	@Nullable
	@Column(name = "logo_ruta", length = 255)
	private String logoRuta;

	@Column(name = "porcentaje_sena_sugerido", nullable = false, precision = 5, scale = 2)
	private BigDecimal porcentajeSenaSugerido = new BigDecimal("30.00");

	@Column(name = "tolerancia_no_show_minutos", nullable = false)
	private int toleranciaNoShowMinutos = 15;

	@Column(name = "horas_anticipacion_cancelacion", nullable = false)
	private int horasAnticipacionCancelacion = 24;

	@Nullable
	@Column(name = "politicas_cancelacion", columnDefinition = "TEXT")
	private String politicasCancelacion;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected ConfiguracionComplejo() {
	}

	public ConfiguracionComplejo(
		String nombre,
		String direccion,
		String telefono,
		BigDecimal porcentajeSenaSugerido,
		int toleranciaNoShowMinutos,
		int horasAnticipacionCancelacion,
		@Nullable String politicasCancelacion
	) {
		this.nombre = nombre;
		this.direccion = direccion;
		this.telefono = telefono;
		this.porcentajeSenaSugerido = porcentajeSenaSugerido;
		this.toleranciaNoShowMinutos = toleranciaNoShowMinutos;
		this.horasAnticipacionCancelacion = horasAnticipacionCancelacion;
		this.politicasCancelacion = politicasCancelacion;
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

	@Nullable
	public String getRazonSocial() {
		return razonSocial;
	}

	public void setRazonSocial(@Nullable String razonSocial) {
		this.razonSocial = razonSocial;
	}

	@Nullable
	public String getCuit() {
		return cuit;
	}

	public void setCuit(@Nullable String cuit) {
		this.cuit = cuit;
	}

	public String getDireccion() {
		return direccion;
	}

	public void setDireccion(String direccion) {
		this.direccion = direccion;
	}

	public String getTelefono() {
		return telefono;
	}

	public void setTelefono(String telefono) {
		this.telefono = telefono;
	}

	@Nullable
	public String getEmailContacto() {
		return emailContacto;
	}

	public void setEmailContacto(@Nullable String emailContacto) {
		this.emailContacto = emailContacto;
	}

	@Nullable
	public String getLogoRuta() {
		return logoRuta;
	}

	public void setLogoRuta(@Nullable String logoRuta) {
		this.logoRuta = logoRuta;
	}

	public BigDecimal getPorcentajeSenaSugerido() {
		return porcentajeSenaSugerido;
	}

	public void setPorcentajeSenaSugerido(BigDecimal porcentajeSenaSugerido) {
		this.porcentajeSenaSugerido = porcentajeSenaSugerido;
	}

	public int getToleranciaNoShowMinutos() {
		return toleranciaNoShowMinutos;
	}

	public void setToleranciaNoShowMinutos(int toleranciaNoShowMinutos) {
		this.toleranciaNoShowMinutos = toleranciaNoShowMinutos;
	}

	public int getHorasAnticipacionCancelacion() {
		return horasAnticipacionCancelacion;
	}

	public void setHorasAnticipacionCancelacion(int horasAnticipacionCancelacion) {
		this.horasAnticipacionCancelacion = horasAnticipacionCancelacion;
	}

	@Nullable
	public String getPoliticasCancelacion() {
		return politicasCancelacion;
	}

	public void setPoliticasCancelacion(@Nullable String politicasCancelacion) {
		this.politicasCancelacion = politicasCancelacion;
	}

	public long getVersion() {
		return version;
	}

}
