package com.bisontx.pago.service;

import com.bisontx.complejo.model.entity.AliasPago;
import com.bisontx.complejo.repository.AliasPagoRepository;
import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.pago.model.dto.PagoResumenView;
import com.bisontx.pago.model.entity.MedioPago;
import com.bisontx.pago.model.entity.Pago;
import com.bisontx.pago.model.entity.TipoMovimientoPago;
import com.bisontx.pago.repository.PagoRepository;
import com.bisontx.turno.model.entity.EstadoTurno;
import com.bisontx.turno.model.entity.Turno;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PagoServiceImpl implements PagoService {

	private final PagoRepository pagoRepository;
	private final UsuarioRepository usuarioRepository;
	private final AliasPagoRepository aliasPagoRepository;

	public PagoServiceImpl(
		PagoRepository pagoRepository,
		UsuarioRepository usuarioRepository,
		AliasPagoRepository aliasPagoRepository
	) {
		this.pagoRepository = pagoRepository;
		this.usuarioRepository = usuarioRepository;
		this.aliasPagoRepository = aliasPagoRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public List<PagoResumenView> listarPorTurno(Long turnoId) {
		return pagoRepository.findByTurnoIdConDetalle(turnoId).stream()
			.map(p -> new PagoResumenView(
				p.getId(),
				p.getTipoMovimiento(),
				p.getTipoMovimiento().getEtiqueta(),
				p.getMonto(),
				p.getMedioPago(),
				p.getMedioPago().getEtiqueta(),
				p.getAliasPago() != null ? p.getAliasPago().getAlias() : null,
				p.getUsuario().getNombreCompleto(),
				p.getMotivo(),
				p.getFechaMovimiento()
			))
			.toList();
	}

	@Override
	@Transactional
	public void registrarIngreso(
		Turno turno,
		Long usuarioId,
		BigDecimal monto,
		MedioPago medioPago,
		@Nullable Long aliasPagoId,
		@Nullable String motivo
	) {
		if (turno.getEstado() == EstadoTurno.CANCELADO) {
			throw new ReglaNegocioException("No se pueden registrar cobros sobre un turno cancelado.");
		}
		if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ReglaNegocioException("El monto a cobrar debe ser mayor a $0,00.");
		}
		BigDecimal montoNormalizado = monto.setScale(2, RoundingMode.HALF_UP);
		if (montoNormalizado.compareTo(turno.getSaldoPendiente()) > 0) {
			throw new ReglaNegocioException(
				"El monto ingresado ($" + montoNormalizado + ") supera el saldo pendiente del turno ($"
					+ turno.getSaldoPendiente() + ")."
			);
		}
		if (medioPago == null) {
			throw new ReglaNegocioException("Seleccioná un medio de pago válido.");
		}

		AliasPago aliasDestino = resolverAliasPago(medioPago, aliasPagoId);
		Usuario operador = usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ReglaNegocioException("Operador no encontrado para registrar el pago."));

		Pago pago = new Pago(
			turno,
			operador,
			aliasDestino,
			null,
			TipoMovimientoPago.INGRESO,
			montoNormalizado,
			medioPago,
			motivo,
			LocalDateTime.now()
		);
		pagoRepository.save(pago);
		turno.aplicarIngreso(montoNormalizado);
	}

	@Override
	@Transactional
	public void registrarReembolsoCancelacion(
		Turno turno,
		Long usuarioId,
		MedioPago medioPago,
		@Nullable Long aliasPagoId,
		@Nullable String motivo
	) {
		BigDecimal montoDevolver = turno.getMontoPagado().setScale(2, RoundingMode.HALF_UP);
		if (montoDevolver.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ReglaNegocioException("El turno no registra montos cobrados para reembolsar.");
		}
		if (medioPago == null) {
			throw new ReglaNegocioException("Seleccioná el medio de devolución del reembolso.");
		}

		AliasPago aliasOrigen = resolverAliasPago(medioPago, aliasPagoId);
		Usuario operador = usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ReglaNegocioException("Operador no encontrado para registrar el reembolso."));

		String motivoFinal = (motivo != null && !motivo.isBlank())
			? motivo.trim()
			: "Reembolso por cancelación de turno";

		Pago egreso = new Pago(
			turno,
			operador,
			aliasOrigen,
			null,
			TipoMovimientoPago.EGRESO,
			montoDevolver,
			medioPago,
			motivoFinal,
			LocalDateTime.now()
		);
		pagoRepository.save(egreso);
		turno.marcarCanceladoConReembolso();
	}

	@Nullable
	private AliasPago resolverAliasPago(MedioPago medioPago, @Nullable Long aliasPagoId) {
		if (medioPago == MedioPago.TRANSFERENCIA) {
			if (aliasPagoId == null) {
				throw new ReglaNegocioException("Debés seleccionar un alias de cobro cuando el medio es Transferencia.");
			}
			AliasPago alias = aliasPagoRepository.findById(aliasPagoId)
				.orElseThrow(() -> new ReglaNegocioException("El alias de cobro seleccionado no existe."));
			if (!alias.isActivo()) {
				throw new ReglaNegocioException("El alias seleccionado está inactivo.");
			}
			return alias;
		}
		if (aliasPagoId != null && medioPago == MedioPago.QR) {
			AliasPago alias = aliasPagoRepository.findById(aliasPagoId)
				.orElseThrow(() -> new ReglaNegocioException("El alias de cobro seleccionado para QR no existe."));
			if (!alias.isActivo()) {
				throw new ReglaNegocioException("El alias seleccionado para QR está inactivo.");
			}
			return alias;
		}
		return null;
	}

}
