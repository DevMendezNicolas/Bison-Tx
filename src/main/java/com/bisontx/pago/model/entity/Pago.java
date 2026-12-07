package com.bisontx.pago.model.entity;

import com.bisontx.common.model.entity.EntidadAuditable;
import com.bisontx.complejo.model.entity.AliasPago;
import com.bisontx.turno.model.entity.Turno;
import com.bisontx.usuario.model.entity.Usuario;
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
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.jspecify.annotations.Nullable;

@Entity
@Table(
	name = "pagos",
	indexes = {
		@Index(name = "idx_pago_turno", columnList = "turno_id"),
		@Index(name = "idx_pago_fecha", columnList = "fecha_movimiento")
	}
)
public class Pago extends EntidadAuditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "turno_id", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_pago_turno"))
	private Turno turno;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "usuario_id", nullable = false, updatable = false, foreignKey = @ForeignKey(name = "fk_pago_usuario"))
	private Usuario usuario;

	@Nullable
	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "alias_pago_id", updatable = false, foreignKey = @ForeignKey(name = "fk_pago_alias_pago"))
	private AliasPago aliasPago;

	@Nullable
	@Column(name = "sesion_caja_id", updatable = false)
	private Long sesionCajaId;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "tipo_movimiento", nullable = false, updatable = false, length = 15)
	private TipoMovimientoPago tipoMovimiento;

	@Column(name = "monto", nullable = false, updatable = false, precision = 10, scale = 2)
	private BigDecimal monto;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "medio_pago", nullable = false, updatable = false, length = 20)
	private MedioPago medioPago;

	@Nullable
	@Column(name = "motivo", updatable = false, length = 255)
	private String motivo;

	@Column(name = "fecha_movimiento", nullable = false, updatable = false)
	private LocalDateTime fechaMovimiento;

	protected Pago() {
	}

	public Pago(
		Turno turno,
		Usuario usuario,
		@Nullable AliasPago aliasPago,
		@Nullable Long sesionCajaId,
		TipoMovimientoPago tipoMovimiento,
		BigDecimal monto,
		MedioPago medioPago,
		@Nullable String motivo,
		LocalDateTime fechaMovimiento
	) {
		this.turno = turno;
		this.usuario = usuario;
		this.aliasPago = aliasPago;
		this.sesionCajaId = sesionCajaId;
		this.tipoMovimiento = tipoMovimiento;
		this.monto = monto.setScale(2, RoundingMode.HALF_UP);
		this.medioPago = medioPago;
		this.motivo = normalizarMotivo(motivo);
		this.fechaMovimiento = fechaMovimiento;
	}

	@Nullable
	private static String normalizarMotivo(@Nullable String texto) {
		if (texto == null) {
			return null;
		}
		String limpio = texto.trim();
		return limpio.isEmpty() ? null : limpio;
	}

	public Long getId() {
		return id;
	}

	public Turno getTurno() {
		return turno;
	}

	public Usuario getUsuario() {
		return usuario;
	}

	@Nullable
	public AliasPago getAliasPago() {
		return aliasPago;
	}

	@Nullable
	public Long getSesionCajaId() {
		return sesionCajaId;
	}

	public TipoMovimientoPago getTipoMovimiento() {
		return tipoMovimiento;
	}

	public BigDecimal getMonto() {
		return monto;
	}

	public MedioPago getMedioPago() {
		return medioPago;
	}

	@Nullable
	public String getMotivo() {
		return motivo;
	}

	public LocalDateTime getFechaMovimiento() {
		return fechaMovimiento;
	}

}
