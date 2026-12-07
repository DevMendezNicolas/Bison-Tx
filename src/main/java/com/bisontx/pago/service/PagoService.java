package com.bisontx.pago.service;

import com.bisontx.pago.model.dto.PagoResumenView;
import com.bisontx.pago.model.entity.MedioPago;
import com.bisontx.turno.model.entity.Turno;
import java.math.BigDecimal;
import java.util.List;
import org.jspecify.annotations.Nullable;

public interface PagoService {

	List<PagoResumenView> listarPorTurno(Long turnoId);

	void registrarIngreso(
		Turno turno,
		Long usuarioId,
		BigDecimal monto,
		MedioPago medioPago,
		@Nullable Long aliasPagoId,
		@Nullable String motivo
	);

	void registrarReembolsoCancelacion(
		Turno turno,
		Long usuarioId,
		MedioPago medioPago,
		@Nullable Long aliasPagoId,
		@Nullable String motivo
	);

}
