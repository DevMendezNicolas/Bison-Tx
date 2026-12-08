package com.bisontx.turno.model.entity;

import com.bisontx.cancha.model.entity.Cancha;
import com.bisontx.cliente.model.entity.Cliente;
import com.bisontx.common.model.entity.EntidadAuditable;
import com.bisontx.deporte.model.entity.Deporte;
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
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "turnos",
	indexes = {
		@Index(name = "idx_turno_cancha_fecha_estado", columnList = "cancha_id, fecha_operativa, estado"),
		@Index(name = "idx_turno_cancha_intervalo", columnList = "cancha_id, inicio, fin"),
		@Index(name = "idx_turno_serie", columnList = "serie_id"),
		@Index(name = "idx_turno_cliente", columnList = "cliente_id")
	}
)
public class Turno extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cancha_id", nullable = false, foreignKey = @ForeignKey(name = "fk_turno_cancha"))
	private Cancha cancha;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "deporte_id", nullable = false, foreignKey = @ForeignKey(name = "fk_turno_deporte"))
	private Deporte deporte;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "cliente_id", nullable = false, foreignKey = @ForeignKey(name = "fk_turno_cliente"))
	private Cliente cliente;

	@Column(name = "fecha_operativa", nullable = false)
	private LocalDate fechaOperativa;

	@Column(name = "inicio", nullable = false)
	private LocalDateTime inicio;

	@Column(name = "fin", nullable = false)
	private LocalDateTime fin;

	@Column(name = "bloques_consecutivos", nullable = false)
	private int bloquesConsecutivos = 1;

	@Column(name = "duracion_minutos", nullable = false)
	private int duracionMinutos;

	@Column(name = "con_iluminacion", nullable = false)
	private boolean conIluminacion = false;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "estado", nullable = false, length = 20)
	private EstadoTurno estado = EstadoTurno.RESERVADO;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "estado_pago", nullable = false, length = 20)
	private EstadoPago estadoPago = EstadoPago.PENDIENTE;

	@Column(name = "precio_lista", nullable = false, precision = 10, scale = 2)
	private BigDecimal precioLista;

	@Column(name = "monto_iluminacion", nullable = false, precision = 10, scale = 2)
	private BigDecimal montoIluminacion = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

	@Column(name = "descuento_aplicado", nullable = false, precision = 10, scale = 2)
	private BigDecimal descuentoAplicado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

	@Column(name = "precio_final", nullable = false, precision = 10, scale = 2)
	private BigDecimal precioFinal;

	@Column(name = "monto_pagado", nullable = false, precision = 10, scale = 2)
	private BigDecimal montoPagado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

	@Column(name = "saldo_pendiente", nullable = false, precision = 10, scale = 2)
	private BigDecimal saldoPendiente;

	@Column(name = "es_semanal", nullable = false)
	private boolean esSemanal = false;

	@Nullable
	@Column(name = "serie_id", length = 36)
	private String serieId;

	@Nullable
	@Column(name = "orden_serie")
	private Integer ordenSerie;

	@Nullable
	@Column(name = "total_serie")
	private Integer totalSerie;

	@Nullable
	@Column(name = "observaciones", columnDefinition = "TEXT")
	private String observaciones;

	@Version
	@Column(name = "version", nullable = false)
	private long version;

	protected Turno() {
	}

	public Turno(
		Cancha cancha,
		Deporte deporte,
		Cliente cliente,
		LocalDate fechaOperativa,
		LocalDateTime inicio,
		LocalDateTime fin,
		int bloquesConsecutivos,
		int duracionMinutos,
		boolean conIluminacion,
		BigDecimal precioLista,
		BigDecimal montoIluminacion,
		boolean esSemanal,
		@Nullable String serieId,
		@Nullable Integer ordenSerie,
		@Nullable Integer totalSerie,
		@Nullable String observaciones
	) {
		this.cancha = cancha;
		this.deporte = deporte;
		this.cliente = cliente;
		this.fechaOperativa = fechaOperativa;
		this.inicio = inicio;
		this.fin = fin;
		this.bloquesConsecutivos = bloquesConsecutivos;
		this.duracionMinutos = duracionMinutos;
		this.conIluminacion = conIluminacion;
		this.estado = EstadoTurno.RESERVADO;
		this.precioLista = normalizarMonto(precioLista);
		this.montoIluminacion = conIluminacion
			? normalizarMonto(montoIluminacion)
			: BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		this.descuentoAplicado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		this.precioFinal = this.precioLista;
		this.montoPagado = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		this.saldoPendiente = this.precioFinal;
		this.estadoPago = this.precioFinal.compareTo(BigDecimal.ZERO) == 0 ? EstadoPago.PAGADO : EstadoPago.PENDIENTE;
		this.esSemanal = esSemanal;
		this.serieId = serieId;
		this.ordenSerie = ordenSerie;
		this.totalSerie = totalSerie;
		this.observaciones = normalizarTexto(observaciones);
	}

	public void aplicarIngreso(BigDecimal montoIngreso) {
		BigDecimal nuevoPagado = normalizarMonto(this.montoPagado.add(montoIngreso));
		this.montoPagado = nuevoPagado;
		this.saldoPendiente = normalizarMonto(this.precioFinal.subtract(this.montoPagado));
		if (this.saldoPendiente.compareTo(BigDecimal.ZERO) <= 0) {
			this.saldoPendiente = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
			this.estadoPago = EstadoPago.PAGADO;
		} else if (this.montoPagado.compareTo(BigDecimal.ZERO) > 0) {
			this.estadoPago = EstadoPago.SENADO;
		} else {
			this.estadoPago = EstadoPago.PENDIENTE;
		}
		if (this.estado == EstadoTurno.RESERVADO && this.montoPagado.compareTo(BigDecimal.ZERO) > 0) {
			this.estado = EstadoTurno.CONFIRMADO;
		}
	}

	public void actualizarTarifa(
		BigDecimal nuevoPrecioLista,
		boolean conIluminacion,
		BigDecimal nuevoMontoIluminacion
	) {
		this.conIluminacion = conIluminacion;
		this.montoIluminacion = conIluminacion
			? normalizarMonto(nuevoMontoIluminacion)
			: BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		actualizarPrecioLista(nuevoPrecioLista);
	}

	public void actualizarPrecioLista(BigDecimal nuevoPrecioLista) {
		this.precioLista = normalizarMonto(nuevoPrecioLista);
		BigDecimal calculado = this.precioLista.subtract(this.descuentoAplicado);
		if (calculado.compareTo(BigDecimal.ZERO) < 0) {
			calculado = BigDecimal.ZERO;
		}
		this.precioFinal = normalizarMonto(calculado);
		this.saldoPendiente = normalizarMonto(this.precioFinal.subtract(this.montoPagado));
		if (this.saldoPendiente.compareTo(BigDecimal.ZERO) <= 0) {
			this.saldoPendiente = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
			if (this.estadoPago != EstadoPago.REEMBOLSADO) {
				this.estadoPago = EstadoPago.PAGADO;
			}
		} else if (this.montoPagado.compareTo(BigDecimal.ZERO) > 0) {
			this.estadoPago = EstadoPago.SENADO;
		} else {
			this.estadoPago = EstadoPago.PENDIENTE;
		}
	}

	public void marcarCanceladoSinReembolso() {
		this.estado = EstadoTurno.CANCELADO;
		this.saldoPendiente = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
	}

	public void marcarCanceladoConReembolso() {
		this.estado = EstadoTurno.CANCELADO;
		this.estadoPago = EstadoPago.REEMBOLSADO;
		this.saldoPendiente = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
	}

	private static BigDecimal normalizarMonto(BigDecimal monto) {
		return monto.setScale(2, RoundingMode.HALF_UP);
	}

	@Nullable
	private static String normalizarTexto(@Nullable String texto) {
		if (texto == null) {
			return null;
		}
		String limpio = texto.trim();
		return limpio.isEmpty() ? null : limpio;
	}

	public Long getId() {
		return id;
	}

	public Cancha getCancha() {
		return cancha;
	}

	public void setCancha(Cancha cancha) {
		this.cancha = cancha;
	}

	public Deporte getDeporte() {
		return deporte;
	}

	public void setDeporte(Deporte deporte) {
		this.deporte = deporte;
	}

	public Cliente getCliente() {
		return cliente;
	}

	public void setCliente(Cliente cliente) {
		this.cliente = cliente;
	}

	public LocalDate getFechaOperativa() {
		return fechaOperativa;
	}

	public void setFechaOperativa(LocalDate fechaOperativa) {
		this.fechaOperativa = fechaOperativa;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public void setInicio(LocalDateTime inicio) {
		this.inicio = inicio;
	}

	public LocalDateTime getFin() {
		return fin;
	}

	public void setFin(LocalDateTime fin) {
		this.fin = fin;
	}

	public int getBloquesConsecutivos() {
		return bloquesConsecutivos;
	}

	public void setBloquesConsecutivos(int bloquesConsecutivos) {
		this.bloquesConsecutivos = bloquesConsecutivos;
	}

	public int getDuracionMinutos() {
		return duracionMinutos;
	}

	public void setDuracionMinutos(int duracionMinutos) {
		this.duracionMinutos = duracionMinutos;
	}

	public boolean isConIluminacion() {
		return conIluminacion;
	}

	public BigDecimal getMontoIluminacion() {
		return montoIluminacion;
	}

	public EstadoTurno getEstado() {
		return estado;
	}

	public void setEstado(EstadoTurno estado) {
		this.estado = estado;
	}

	public EstadoPago getEstadoPago() {
		return estadoPago;
	}

	public BigDecimal getPrecioLista() {
		return precioLista;
	}

	public BigDecimal getDescuentoAplicado() {
		return descuentoAplicado;
	}

	public BigDecimal getPrecioFinal() {
		return precioFinal;
	}

	public BigDecimal getMontoPagado() {
		return montoPagado;
	}

	public BigDecimal getSaldoPendiente() {
		return saldoPendiente;
	}

	public boolean isEsSemanal() {
		return esSemanal;
	}

	@Nullable
	public String getSerieId() {
		return serieId;
	}

	@Nullable
	public Integer getOrdenSerie() {
		return ordenSerie;
	}

	@Nullable
	public Integer getTotalSerie() {
		return totalSerie;
	}

	public void setTotalSerie(@Nullable Integer totalSerie) {
		this.totalSerie = totalSerie;
	}

	@Nullable
	public String getObservaciones() {
		return observaciones;
	}

	public void setObservaciones(@Nullable String observaciones) {
		this.observaciones = normalizarTexto(observaciones);
	}

	public long getVersion() {
		return version;
	}

}
