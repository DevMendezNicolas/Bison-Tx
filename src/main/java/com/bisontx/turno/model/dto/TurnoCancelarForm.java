package com.bisontx.turno.model.dto;

import com.bisontx.pago.model.entity.MedioPago;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

public record TurnoCancelarForm(
	@Nullable
	String accionPago,

	@Nullable
	MedioPago medioReembolso,

	@Nullable
	Long aliasReembolsoId,

	@Nullable
	Boolean cancelarFuturosSerie,

	@Nullable
	@Size(max = 255, message = "El motivo no puede superar los 255 caracteres")
	String motivo
) {

	public TurnoCancelarForm {
		cancelarFuturosSerie = Boolean.TRUE.equals(cancelarFuturosSerie);
	}

	public boolean cancelarFuturosActivo() {
		return Boolean.TRUE.equals(cancelarFuturosSerie);
	}

}
