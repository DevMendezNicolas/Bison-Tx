package com.bisontx.turno.model.dto;

import com.bisontx.pago.model.entity.MedioPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public record TurnoCobroSaldoForm(
	@NotNull(message = "Ingresá el monto a cobrar")
	@DecimalMin(value = "0.01", message = "El monto debe ser mayor a $0,00")
	BigDecimal monto,

	@NotNull(message = "Seleccioná el medio de pago")
	MedioPago medioPago,

	@Nullable
	Long aliasPagoId,

	@Nullable
	@Size(max = 255, message = "El motivo no puede superar los 255 caracteres")
	String motivo
) {
}
