package com.bisontx.turno.model.dto;

import com.bisontx.pago.model.dto.PagoResumenView;
import com.bisontx.turno.model.entity.EstadoPago;
import com.bisontx.turno.model.entity.EstadoTurno;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record TurnoDetalleView(
	Long id,
	Long canchaId,
	String canchaNombre,
	boolean canchaTieneIluminacion,
	BigDecimal canchaCostoIluminacionBloque,
	Long deporteId,
	String deporteNombre,
	Long clienteId,
	String clienteNombreCompleto,
	String clienteTelefono,
	@Nullable String clienteEmail,
	@Nullable String clienteDni,
	LocalDate fechaOperativa,
	LocalTime horaInicio,
	LocalTime horaFin,
	LocalDateTime inicio,
	LocalDateTime fin,
	boolean finalizaDiaSiguiente,
	int bloquesConsecutivos,
	int duracionMinutos,
	boolean conIluminacion,
	EstadoTurno estado,
	String estadoVisualEtiqueta,
	boolean enCurso,
	boolean finalizado,
	boolean puedeEditarOCancelar,
	EstadoPago estadoPago,
	BigDecimal precioBase,
	BigDecimal montoIluminacion,
	BigDecimal precioLista,
	BigDecimal descuentoAplicado,
	BigDecimal precioFinal,
	BigDecimal montoPagado,
	BigDecimal saldoPendiente,
	boolean esSemanal,
	@Nullable String serieId,
	@Nullable Integer ordenSerie,
	@Nullable Integer totalSerie,
	boolean esUltimaFechaSerie,
	int cantidadFuturosSerie,
	@Nullable String observaciones,
	List<PagoResumenView> pagos,
	List<DeporteCanchaOpcionView> deportesCancha
) {
}
