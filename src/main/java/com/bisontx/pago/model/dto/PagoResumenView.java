package com.bisontx.pago.model.dto;

import com.bisontx.pago.model.entity.MedioPago;
import com.bisontx.pago.model.entity.TipoMovimientoPago;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.jspecify.annotations.Nullable;

public record PagoResumenView(
	Long id,
	TipoMovimientoPago tipoMovimiento,
	String tipoMovimientoEtiqueta,
	BigDecimal monto,
	MedioPago medioPago,
	String medioPagoEtiqueta,
	@Nullable String aliasDestino,
	String operadorNombre,
	@Nullable String motivo,
	LocalDateTime fechaMovimiento
) {
}
