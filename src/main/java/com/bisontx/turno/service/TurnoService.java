package com.bisontx.turno.service;

import com.bisontx.turno.model.dto.AgendaTurnosView;
import com.bisontx.turno.model.dto.CanchaSelectorView;
import com.bisontx.turno.model.dto.DeporteCanchaOpcionView;
import com.bisontx.turno.model.dto.PreviewDisponibilidadView;
import com.bisontx.turno.model.dto.TurnoCancelarForm;
import com.bisontx.turno.model.dto.TurnoCobroSaldoForm;
import com.bisontx.turno.model.dto.TurnoDetalleView;
import com.bisontx.turno.model.dto.TurnoExtenderSerieForm;
import com.bisontx.turno.model.dto.TurnoReprogramarForm;
import com.bisontx.turno.model.dto.TurnoReservaForm;
import com.bisontx.usuario.model.entity.RolUsuario;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.jspecify.annotations.Nullable;

public interface TurnoService {

	AgendaTurnosView obtenerAgenda(@Nullable Long canchaId, @Nullable LocalDate fechaInicio, RolUsuario rolUsuario);

	List<DeporteCanchaOpcionView> listarDeportesHabilitadosCancha(Long canchaId);

	@Nullable
	CanchaSelectorView obtenerResumenCancha(Long canchaId);

	PreviewDisponibilidadView previsualizarDisponibilidad(
		Long canchaId,
		@Nullable LocalDate fechaOperativa,
		@Nullable LocalTime horaInicio,
		@Nullable Long deporteId,
		int bloquesConsecutivos,
		boolean conIluminacion,
		boolean esSemanal,
		@Nullable Integer cantidadSemanas,
		@Nullable Long excluirTurnoId,
		RolUsuario rolUsuario
	);

	int reservar(TurnoReservaForm form, Long usuarioId, RolUsuario rolUsuario);

	TurnoDetalleView obtenerDetalle(Long turnoId, RolUsuario rolUsuario);

	void registrarCobroSaldo(Long turnoId, TurnoCobroSaldoForm form, Long usuarioId);

	int reprogramar(Long turnoId, TurnoReprogramarForm form, RolUsuario rolUsuario);

	int extenderSerie(Long turnoId, TurnoExtenderSerieForm form, RolUsuario rolUsuario);

	int cancelar(Long turnoId, TurnoCancelarForm form, Long usuarioId, RolUsuario rolUsuario);

	long contarTurnosActivosDeHoy();

}
