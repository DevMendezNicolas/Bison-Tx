package com.bisontx.turno.service;

import com.bisontx.cancha.model.entity.Cancha;
import com.bisontx.cancha.model.entity.CanchaDeporte;
import com.bisontx.cancha.model.entity.HorarioCancha;
import com.bisontx.cancha.repository.CanchaDeporteRepository;
import com.bisontx.cancha.repository.CanchaRepository;
import com.bisontx.cancha.repository.HorarioCanchaRepository;
import com.bisontx.cliente.model.dto.ClienteDatosReserva;
import com.bisontx.cliente.model.entity.Cliente;
import com.bisontx.cliente.service.ClienteService;
import com.bisontx.complejo.model.dto.ConfiguracionComplejoForm;
import com.bisontx.complejo.service.ComplejoService;
import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.pago.model.dto.PagoResumenView;
import com.bisontx.pago.model.entity.MedioPago;
import com.bisontx.pago.service.PagoService;
import com.bisontx.turno.model.dto.AgendaTurnosView;
import com.bisontx.turno.model.dto.CanchaSelectorView;
import com.bisontx.turno.model.dto.CeldaAgendaView;
import com.bisontx.turno.model.dto.ColumnaHorarioView;
import com.bisontx.turno.model.dto.DeporteCanchaOpcionView;
import com.bisontx.turno.model.dto.FilaDiaAgendaView;
import com.bisontx.turno.model.dto.PreviewDisponibilidadView;
import com.bisontx.turno.model.dto.TurnoCancelarForm;
import com.bisontx.turno.model.dto.TurnoCobroSaldoForm;
import com.bisontx.turno.model.dto.TurnoDetalleView;
import com.bisontx.turno.model.dto.TurnoExtenderSerieForm;
import com.bisontx.turno.model.dto.TurnoReprogramarForm;
import com.bisontx.turno.model.dto.TurnoReservaForm;
import com.bisontx.turno.model.entity.EstadoTurno;
import com.bisontx.turno.model.entity.Turno;
import com.bisontx.turno.repository.TurnoRepository;
import com.bisontx.usuario.model.entity.RolUsuario;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TurnoServiceImpl implements TurnoService {

	private static final int INTERVALO_GRILLA_MINUTOS = 15;
	private static final int MAX_BLOQUES_CONSECUTIVOS = 3;
	private static final int DIAS_VENTANA_AGENDA = 7;
	private static final int MIN_SEMANAS_SERIE = 2;
	private static final int MAX_SEMANAS_SERIE = 24;
	private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
	private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	private static final DateTimeFormatter FORMATO_FECHA_CORTA = DateTimeFormatter.ofPattern("dd/MM");

	private final TurnoRepository turnoRepository;
	private final CanchaRepository canchaRepository;
	private final CanchaDeporteRepository canchaDeporteRepository;
	private final HorarioCanchaRepository horarioCanchaRepository;
	private final ClienteService clienteService;
	private final PagoService pagoService;
	private final ComplejoService complejoService;

	public TurnoServiceImpl(
		TurnoRepository turnoRepository,
		CanchaRepository canchaRepository,
		CanchaDeporteRepository canchaDeporteRepository,
		HorarioCanchaRepository horarioCanchaRepository,
		ClienteService clienteService,
		PagoService pagoService,
		ComplejoService complejoService
	) {
		this.turnoRepository = turnoRepository;
		this.canchaRepository = canchaRepository;
		this.canchaDeporteRepository = canchaDeporteRepository;
		this.horarioCanchaRepository = horarioCanchaRepository;
		this.clienteService = clienteService;
		this.pagoService = pagoService;
		this.complejoService = complejoService;
	}

	@Override
	@Transactional(readOnly = true)
	public AgendaTurnosView obtenerAgenda(@Nullable Long canchaId, @Nullable LocalDate fechaInicio, RolUsuario rolUsuario) {
		LocalDateTime ahora = LocalDateTime.now();
		LocalDate hoy = ahora.toLocalDate();
		LocalDate inicioVentana = fechaInicio != null ? fechaInicio : hoy;
		LocalDate finVentana = inicioVentana.plusDays(DIAS_VENTANA_AGENDA - 1L);
		boolean puedeReservarPasado = puedeReservarEnPasado(rolUsuario);

		List<Cancha> canchasActivas = canchaRepository.findByActivoTrueOrderByNombreAsc();
		List<CanchaSelectorView> selectores = canchasActivas.stream()
			.map(this::aSelectorView)
			.toList();

		if (canchasActivas.isEmpty()) {
			return new AgendaTurnosView(
				List.of(),
				null,
				inicioVentana,
				finVentana,
				inicioVentana.minusDays(DIAS_VENTANA_AGENDA),
				inicioVentana.plusDays(DIAS_VENTANA_AGENDA),
				hoy,
				puedeReservarPasado,
				List.of(),
				List.of(),
				List.of()
			);
		}

		Cancha canchaSeleccionada = seleccionarCanchaHabilitada(canchasActivas, canchaId);
		List<DeporteCanchaOpcionView> deportesCancha = mapearDeportesActivos(canchaSeleccionada.getId());
		int maxDuracionMinutos = deportesCancha.stream()
			.mapToInt(DeporteCanchaOpcionView::duracionTurnoMinutos)
			.max()
			.orElse(INTERVALO_GRILLA_MINUTOS);
		Map<DayOfWeek, HorarioCancha> horariosPorDia = cargarMapaHorarios(canchaSeleccionada.getId());

		List<Turno> turnosVentana = turnoRepository.findActivosEnRangoParaAgenda(
			canchaSeleccionada.getId(),
			inicioVentana,
			finVentana,
			EstadoTurno.CANCELADO
		);

		RangoGrilla rangoGrilla = calcularRangoGrilla(horariosPorDia.values(), turnosVentana);
		List<ColumnaHorarioView> columnas = construirColumnasHorario(rangoGrilla);

		ResumenSeries resumenSeries = calcularResumenActivoPorSeries(turnosVentana);
		Map<LocalDate, List<Turno>> turnosPorFecha = new HashMap<>();
		for (Turno turno : turnosVentana) {
			turnosPorFecha.computeIfAbsent(turno.getFechaOperativa(), k -> new ArrayList<>()).add(turno);
		}

		List<FilaDiaAgendaView> filas = new ArrayList<>(DIAS_VENTANA_AGENDA);
		for (int i = 0; i < DIAS_VENTANA_AGENDA; i++) {
			LocalDate fecha = inicioVentana.plusDays(i);
			HorarioCancha horarioDia = horariosPorDia.get(fecha.getDayOfWeek());
			List<Turno> turnosDia = turnosPorFecha.getOrDefault(fecha, List.of());
			filas.add(construirFilaDia(
				fecha,
				hoy,
				ahora,
				horarioDia,
				rangoGrilla,
				columnas,
				turnosDia,
				maxDuracionMinutos,
				resumenSeries
			));
		}

		return new AgendaTurnosView(
			selectores,
			aSelectorView(canchaSeleccionada),
			inicioVentana,
			finVentana,
			inicioVentana.minusDays(DIAS_VENTANA_AGENDA),
			inicioVentana.plusDays(DIAS_VENTANA_AGENDA),
			hoy,
			puedeReservarPasado,
			deportesCancha,
			columnas,
			filas
		);
	}

	@Override
	@Transactional(readOnly = true)
	public List<DeporteCanchaOpcionView> listarDeportesHabilitadosCancha(Long canchaId) {
		return mapearDeportesActivos(canchaId);
	}

	@Override
	@Transactional(readOnly = true)
	@Nullable
	public CanchaSelectorView obtenerResumenCancha(Long canchaId) {
		return canchaRepository.findById(canchaId)
			.map(this::aSelectorView)
			.orElse(null);
	}

	@Override
	@Transactional(readOnly = true)
	public PreviewDisponibilidadView previsualizarDisponibilidad(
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
	) {
		LocalDateTime ahora = LocalDateTime.now();
		int bloques = Math.max(1, Math.min(bloquesConsecutivos, MAX_BLOQUES_CONSECUTIVOS));
		ConfiguracionComplejoForm config = complejoService.obtenerFormularioConfiguracion();
		BigDecimal porcentajeSena = config.porcentajeSenaSugerido();
		BigDecimal cero = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

		Cancha cancha = canchaRepository.findById(canchaId).orElse(null);
		if (cancha == null || !cancha.isActivo()) {
			return new PreviewDisponibilidadView(
				true,
				false,
				"La cancha seleccionada no está habilitada para operar.",
				null,
				0,
				null,
				false,
				false,
				null,
				cero,
				cero,
				cero,
				porcentajeSena,
				cero,
				esSemanal,
				cero,
				null,
				null
			);
		}

		CanchaDeporte canchaDeporte = deporteId != null
			? buscarCanchaDeporteActivo(canchaId, deporteId)
			: null;

		if (canchaDeporte == null) {
			return new PreviewDisponibilidadView(
				false,
				false,
				"Seleccioná un deporte habilitado en esta cancha para ver duración y precio.",
				null,
				0,
				null,
				false,
				false,
				null,
				cero,
				cero,
				cero,
				porcentajeSena,
				cero,
				esSemanal,
				cero,
				null,
				null
			);
		}

		boolean iluminacionAplicada = conIluminacion && cancha.isIluminacion();
		int duracionTotal = canchaDeporte.getDuracionTurnoMinutos() * bloques;
		BigDecimal precioBase = canchaDeporte.getPrecioTurno()
			.multiply(BigDecimal.valueOf(bloques))
			.setScale(2, RoundingMode.HALF_UP);
		BigDecimal montoIluminacion = calcularMontoIluminacion(cancha, iluminacionAplicada, bloques);
		BigDecimal precioTotal = precioBase.add(montoIluminacion).setScale(2, RoundingMode.HALF_UP);
		BigDecimal senaSugerida = calcularSenaSugerida(precioTotal, porcentajeSena);

		if (fechaOperativa == null || horaInicio == null) {
			return new PreviewDisponibilidadView(
				false,
				false,
				"Elegí fecha y hora de inicio para validar disponibilidad en la agenda.",
				canchaDeporte.getDeporte().getNombre(),
				duracionTotal,
				null,
				false,
				false,
				null,
				precioBase,
				montoIluminacion,
				precioTotal,
				porcentajeSena,
				senaSugerida,
				esSemanal,
				precioTotal,
				null,
				null
			);
		}

		Map<DayOfWeek, HorarioCancha> horariosPorDia = cargarMapaHorarios(canchaId);
		Set<Long> excluidos = excluirTurnoId != null ? Set.of(excluirTurnoId) : Set.of();

		ResultadoValidacionIntervalo validacionBase = validarIntervalo(
			canchaId,
			fechaOperativa,
			horaInicio,
			duracionTotal,
			horariosPorDia,
			excluidos
		);

		LocalDateTime inicioBaseDt = validacionBase.inicioReal();
		LocalDateTime finBaseDt = validacionBase.finReal();
		LocalTime horaFinBase = finBaseDt != null ? finBaseDt.toLocalTime() : null;
		boolean iniciaDiaSiguiente = inicioBaseDt != null && inicioBaseDt.toLocalDate().isAfter(fechaOperativa);
		LocalDate fechaRealInicio = inicioBaseDt != null ? inicioBaseDt.toLocalDate() : null;

		if (!validacionBase.valido()) {
			return new PreviewDisponibilidadView(
				true,
				false,
				validacionBase.motivoError(),
				canchaDeporte.getDeporte().getNombre(),
				duracionTotal,
				horaFinBase,
				validacionBase.finalizaDiaSiguiente(),
				iniciaDiaSiguiente,
				fechaRealInicio,
				precioBase,
				montoIluminacion,
				precioTotal,
				porcentajeSena,
				senaSugerida,
				esSemanal,
				precioTotal,
				null,
				null
			);
		}

		boolean incluyeHorarioPasado = finBaseDt != null && !finBaseDt.isAfter(ahora);

		if (incluyeHorarioPasado && !puedeReservarEnPasado(rolUsuario)) {
			return new PreviewDisponibilidadView(
				true,
				false,
				"No podés agendar turnos en horarios ya finalizados. Consultá con un Encargado o Super Administrador si corresponde a una carga administrativa.",
				canchaDeporte.getDeporte().getNombre(),
				duracionTotal,
				horaFinBase,
				validacionBase.finalizaDiaSiguiente(),
				iniciaDiaSiguiente,
				fechaRealInicio,
				precioBase,
				montoIluminacion,
				precioTotal,
				porcentajeSena,
				senaSugerida,
				esSemanal,
				precioTotal,
				null,
				null
			);
		}

		String detalleSerie = null;
		if (esSemanal) {
			int semanas = cantidadSemanas != null ? cantidadSemanas : 4;
			if (semanas < MIN_SEMANAS_SERIE || semanas > MAX_SEMANAS_SERIE) {
				return new PreviewDisponibilidadView(
					true,
					false,
					"Para turnos semanales indicá entre " + MIN_SEMANAS_SERIE + " y " + MAX_SEMANAS_SERIE + " semanas.",
					canchaDeporte.getDeporte().getNombre(),
					duracionTotal,
					horaFinBase,
					validacionBase.finalizaDiaSiguiente(),
					iniciaDiaSiguiente,
					fechaRealInicio,
					precioBase,
					montoIluminacion,
					precioTotal,
					porcentajeSena,
					senaSugerida,
					true,
					precioTotal,
					null,
					null
				);
			}

			for (int i = 1; i < semanas; i++) {
				LocalDate fechaFutura = fechaOperativa.plusWeeks(i);
				ResultadoValidacionIntervalo check = validarIntervalo(
					canchaId,
					fechaFutura,
					horaInicio,
					duracionTotal,
					horariosPorDia,
					excluidos
				);
				if (!check.valido()) {
					return new PreviewDisponibilidadView(
						true,
						false,
						"Conflicto en semana " + (i + 1) + " (" + fechaFutura.format(FORMATO_FECHA) + "): " + check.motivoError(),
						canchaDeporte.getDeporte().getNombre(),
						duracionTotal,
						horaFinBase,
						validacionBase.finalizaDiaSiguiente(),
						iniciaDiaSiguiente,
						fechaRealInicio,
						precioBase,
						montoIluminacion,
						precioTotal,
						porcentajeSena,
						senaSugerida,
						true,
						precioTotal,
						null,
						null
					);
				}
				LocalDateTime finCheck = check.finReal();
				if (finCheck != null && !finCheck.isAfter(ahora)) {
					if (!puedeReservarEnPasado(rolUsuario)) {
						return new PreviewDisponibilidadView(
							true,
							false,
							"La semana " + (i + 1) + " (" + fechaFutura.format(FORMATO_FECHA) + ") corresponde a un horario ya finalizado.",
							canchaDeporte.getDeporte().getNombre(),
							duracionTotal,
							horaFinBase,
							validacionBase.finalizaDiaSiguiente(),
							iniciaDiaSiguiente,
							fechaRealInicio,
							precioBase,
							montoIluminacion,
							precioTotal,
							porcentajeSena,
							senaSugerida,
							true,
							precioTotal,
							null,
							null
						);
					}
					incluyeHorarioPasado = true;
				}
			}

			LocalDate ultimaFecha = fechaOperativa.plusWeeks(semanas - 1L);
			detalleSerie = "Serie semanal disponible: " + semanas + " fechas consecutivas (del "
				+ fechaOperativa.format(FORMATO_FECHA) + " al " + ultimaFecha.format(FORMATO_FECHA) + ").";
		}

		String advertenciaPasado = incluyeHorarioPasado
			? "Horario finalizado: carga administrativa retroactiva habilitada para tu rol (" + rolUsuario.getEtiqueta() + ")."
			: null;

		return new PreviewDisponibilidadView(
			true,
			true,
			"Horario disponible en la cancha.",
			canchaDeporte.getDeporte().getNombre(),
			duracionTotal,
			horaFinBase,
			validacionBase.finalizaDiaSiguiente(),
			iniciaDiaSiguiente,
			fechaRealInicio,
			precioBase,
			montoIluminacion,
			precioTotal,
			porcentajeSena,
			senaSugerida,
			esSemanal,
			precioTotal,
			detalleSerie,
			advertenciaPasado
		);
	}

	@Override
	@Transactional
	public int reservar(TurnoReservaForm form, Long usuarioId, RolUsuario rolUsuario) {
		LocalDateTime ahora = LocalDateTime.now();
		if (form.horaInicio() == null) {
			throw new ReglaNegocioException("Debés indicar el horario de inicio del turno.");
		}
		if (form.deporteId() == null) {
			throw new ReglaNegocioException("Debés seleccionar un deporte habilitado en esta cancha.");
		}

		Cancha cancha = canchaRepository.findByIdForUpdate(form.canchaId())
			.orElseThrow(() -> new ReglaNegocioException("La cancha seleccionada no existe."));
		if (!cancha.isActivo()) {
			throw new ReglaNegocioException("La cancha seleccionada está desactivada y no acepta turnos.");
		}

		CanchaDeporte canchaDeporte = buscarCanchaDeporteActivo(cancha.getId(), form.deporteId());
		if (canchaDeporte == null) {
			throw new ReglaNegocioException("El deporte seleccionado no está habilitado en esta cancha.");
		}

		if (form.conIluminacionActiva() && !cancha.isIluminacion()) {
			throw new ReglaNegocioException("Esta cancha no cuenta con iluminación nocturna habilitada.");
		}

		int bloques = Math.max(1, Math.min(form.bloquesConsecutivos(), MAX_BLOQUES_CONSECUTIVOS));
		int duracionTotal = canchaDeporte.getDuracionTurnoMinutos() * bloques;
		boolean conIluminacion = form.conIluminacionActiva() && cancha.isIluminacion();
		BigDecimal precioBase = canchaDeporte.getPrecioTurno()
			.multiply(BigDecimal.valueOf(bloques))
			.setScale(2, RoundingMode.HALF_UP);
		BigDecimal montoIluminacion = calcularMontoIluminacion(cancha, conIluminacion, bloques);
		BigDecimal precioLista = precioBase.add(montoIluminacion).setScale(2, RoundingMode.HALF_UP);

		int cantidadFechas = 1;
		if (form.esSemanalActivo()) {
			int semanas = form.cantidadSemanas() != null ? form.cantidadSemanas() : 4;
			if (semanas < MIN_SEMANAS_SERIE || semanas > MAX_SEMANAS_SERIE) {
				throw new ReglaNegocioException(
					"Una serie semanal debe tener entre " + MIN_SEMANAS_SERIE + " y " + MAX_SEMANAS_SERIE + " semanas."
				);
			}
			cantidadFechas = semanas;
		}

		Map<DayOfWeek, HorarioCancha> horariosPorDia = cargarMapaHorarios(cancha.getId());
		List<IntervaloConfirmado> intervalos = new ArrayList<>(cantidadFechas);
		for (int i = 0; i < cantidadFechas; i++) {
			LocalDate fecha = form.fechaOperativa().plusWeeks(i);
			ResultadoValidacionIntervalo validacion = validarIntervalo(
				cancha.getId(),
				fecha,
				form.horaInicio(),
				duracionTotal,
				horariosPorDia,
				Set.of()
			);
			LocalDateTime inicioReal = validacion.inicioReal();
			LocalDateTime finReal = validacion.finReal();
			if (!validacion.valido() || inicioReal == null || finReal == null) {
				String prefijo = cantidadFechas > 1
					? "Semana " + (i + 1) + " (" + fecha.format(FORMATO_FECHA) + "): "
					: "";
				throw new ReglaNegocioException(prefijo + validacion.motivoError());
			}
			if (!finReal.isAfter(ahora) && !puedeReservarEnPasado(rolUsuario)) {
				throw new ReglaNegocioException(
					"No podés agendar turnos en horarios ya finalizados. Consultá con un Encargado o Super Administrador si corresponde a una carga administrativa."
				);
			}
			intervalos.add(new IntervaloConfirmado(fecha, inicioReal, finReal));
		}

		BigDecimal montoACobrar = resolverMontoInicial(form, precioLista);
		MedioPago medioPagoInicial = form.medioPago();
		if (montoACobrar.compareTo(BigDecimal.ZERO) > 0 && medioPagoInicial == null) {
			throw new ReglaNegocioException("Seleccioná el medio de pago para registrar el cobro inicial.");
		}

		Cliente cliente = clienteService.resolverORegistrarDesdeReserva(
			new ClienteDatosReserva(
				form.clienteId(),
				form.clienteNombre(),
				form.clienteApellido(),
				form.clienteTelefono(),
				form.clienteEmail(),
				form.clienteDni()
			)
		);

		String serieId = form.esSemanalActivo() ? UUID.randomUUID().toString() : null;
		List<Turno> turnosCreados = new ArrayList<>(cantidadFechas);

		for (int i = 0; i < intervalos.size(); i++) {
			IntervaloConfirmado intervalo = intervalos.get(i);
			Turno turno = new Turno(
				cancha,
				canchaDeporte.getDeporte(),
				cliente,
				intervalo.fechaOperativa(),
				intervalo.inicio(),
				intervalo.fin(),
				bloques,
				duracionTotal,
				conIluminacion,
				precioLista,
				montoIluminacion,
				form.esSemanalActivo(),
				serieId,
				form.esSemanalActivo() ? (i + 1) : null,
				form.esSemanalActivo() ? cantidadFechas : null,
				form.observaciones()
			);
			turnosCreados.add(turnoRepository.save(turno));
		}

		if (montoACobrar.compareTo(BigDecimal.ZERO) > 0 && medioPagoInicial != null) {
			Turno primerTurno = turnosCreados.getFirst();
			String motivoCobro = montoACobrar.compareTo(precioLista) == 0
				? "Pago total al reservar"
				: "Seña inicial al reservar";
			pagoService.registrarIngreso(
				primerTurno,
				usuarioId,
				montoACobrar,
				medioPagoInicial,
				form.aliasPagoId(),
				motivoCobro
			);
		}

		return turnosCreados.size();
	}

	@Override
	@Transactional(readOnly = true)
	public TurnoDetalleView obtenerDetalle(Long turnoId, RolUsuario rolUsuario) {
		LocalDateTime ahora = LocalDateTime.now();
		Turno turno = turnoRepository.findByIdConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno solicitado no existe."));

		List<PagoResumenView> pagos = pagoService.listarPorTurno(turnoId);
		List<DeporteCanchaOpcionView> deportesCancha = new ArrayList<>(mapearDeportesActivos(turno.getCancha().getId()));
		boolean deporteSigueActivo = deportesCancha.stream()
			.anyMatch(d -> d.deporteId().equals(turno.getDeporte().getId()));
		if (!deporteSigueActivo) {
			int bloquesTurno = Math.max(1, turno.getBloquesConsecutivos());
			int duracionUnitaria = Math.max(INTERVALO_GRILLA_MINUTOS, turno.getDuracionMinutos() / bloquesTurno);
			BigDecimal baseTurno = turno.getPrecioLista().subtract(turno.getMontoIluminacion());
			if (baseTurno.compareTo(BigDecimal.ZERO) < 0) {
				baseTurno = BigDecimal.ZERO;
			}
			BigDecimal precioUnitario = baseTurno
				.divide(BigDecimal.valueOf(bloquesTurno), 2, RoundingMode.HALF_UP);
			deportesCancha.add(new DeporteCanchaOpcionView(
				turno.getDeporte().getId(),
				turno.getDeporte().getNombre(),
				duracionUnitaria,
				precioUnitario,
				false
			));
		}

		boolean esUltimaFechaSerie = false;
		int cantidadFuturosSerie = 0;
		if (turno.isEsSemanal() && turno.getSerieId() != null && turno.getOrdenSerie() != null) {
			List<Turno> futurosActivos = turnoRepository.findFuturosActivosDeSerie(
				turno.getSerieId(),
				turno.getOrdenSerie(),
				EstadoTurno.CANCELADO
			);
			cantidadFuturosSerie = Math.max(0, futurosActivos.size() - 1);
			if (turno.getEstado() != EstadoTurno.CANCELADO) {
				Integer maxOrden = futurosActivos.stream()
					.map(Turno::getOrdenSerie)
					.filter(o -> o != null)
					.max(Integer::compareTo)
					.orElse(turno.getOrdenSerie());
				esUltimaFechaSerie = turno.getOrdenSerie().equals(maxOrden);
			}
		}

		boolean finalizaDiaSiguiente = turno.getFin().toLocalDate().isAfter(turno.getFechaOperativa());
		boolean finalizado = esTurnoFinalizado(turno, ahora);
		boolean enCurso = turno.getEstado() != EstadoTurno.CANCELADO
			&& !turno.getInicio().isAfter(ahora)
			&& turno.getFin().isAfter(ahora);
		String estadoVisualEtiqueta = resolverEstadoVisual(turno, ahora);
		boolean puedeEditarOCancelar = turno.getEstado() != EstadoTurno.CANCELADO
			&& (!finalizado || puedeModificarOCancelarFinalizado(rolUsuario));

		BigDecimal montoIluminacion = turno.getMontoIluminacion();
		BigDecimal precioBase = turno.getPrecioLista().subtract(montoIluminacion);
		if (precioBase.compareTo(BigDecimal.ZERO) < 0) {
			precioBase = BigDecimal.ZERO;
		}
		precioBase = precioBase.setScale(2, RoundingMode.HALF_UP);

		return new TurnoDetalleView(
			turno.getId(),
			turno.getCancha().getId(),
			turno.getCancha().getNombre(),
			turno.getCancha().isIluminacion(),
			turno.getCancha().getCostoIluminacion(),
			turno.getDeporte().getId(),
			turno.getDeporte().getNombre(),
			turno.getCliente().getId(),
			turno.getCliente().getNombreCompleto(),
			turno.getCliente().getTelefono(),
			turno.getCliente().getEmail(),
			turno.getCliente().getDni(),
			turno.getFechaOperativa(),
			turno.getInicio().toLocalTime(),
			turno.getFin().toLocalTime(),
			turno.getInicio(),
			turno.getFin(),
			finalizaDiaSiguiente,
			turno.getBloquesConsecutivos(),
			turno.getDuracionMinutos(),
			turno.isConIluminacion(),
			turno.getEstado(),
			estadoVisualEtiqueta,
			enCurso,
			finalizado,
			puedeEditarOCancelar,
			turno.getEstadoPago(),
			precioBase,
			montoIluminacion,
			turno.getPrecioLista(),
			turno.getDescuentoAplicado(),
			turno.getPrecioFinal(),
			turno.getMontoPagado(),
			turno.getSaldoPendiente(),
			turno.isEsSemanal(),
			turno.getSerieId(),
			turno.getOrdenSerie(),
			turno.getTotalSerie(),
			esUltimaFechaSerie,
			cantidadFuturosSerie,
			turno.getObservaciones(),
			pagos,
			deportesCancha
		);
	}

	@Override
	@Transactional
	public void registrarCobroSaldo(Long turnoId, TurnoCobroSaldoForm form, Long usuarioId) {
		Turno turno = turnoRepository.findByIdConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));
		canchaRepository.findByIdForUpdate(turno.getCancha().getId())
			.orElseThrow(() -> new ReglaNegocioException("La cancha del turno no existe."));
		turno = turnoRepository.findByIdForUpdateConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));
		if (turno.getEstado() == EstadoTurno.CANCELADO) {
			throw new ReglaNegocioException("No se puede cobrar saldo sobre un turno cancelado.");
		}
		if (turno.getSaldoPendiente().compareTo(BigDecimal.ZERO) <= 0) {
			throw new ReglaNegocioException("Este turno ya se encuentra totalmente pagado.");
		}

		String motivo = (form.motivo() != null && !form.motivo().isBlank())
			? form.motivo().trim()
			: "Cobro de saldo del turno";

		pagoService.registrarIngreso(
			turno,
			usuarioId,
			form.monto(),
			form.medioPago(),
			form.aliasPagoId(),
			motivo
		);
		turnoRepository.save(turno);
	}

	@Override
	@Transactional
	public int reprogramar(Long turnoId, TurnoReprogramarForm form, RolUsuario rolUsuario) {
		LocalDateTime ahora = LocalDateTime.now();
		Turno turnoBase = turnoRepository.findByIdConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));
		if (turnoBase.getEstado() == EstadoTurno.CANCELADO) {
			throw new ReglaNegocioException("No se puede modificar un turno cancelado.");
		}
		if (esTurnoFinalizado(turnoBase, ahora) && !puedeModificarOCancelarFinalizado(rolUsuario)) {
			throw new ReglaNegocioException(
				"Este turno ya finalizó y quedó en solo lectura operativa. Solo un Super Administrador puede modificarlo o cancelarlo por corrección administrativa."
			);
		}

		Cancha cancha = canchaRepository.findByIdForUpdate(turnoBase.getCancha().getId())
			.orElseThrow(() -> new ReglaNegocioException("La cancha del turno no existe."));
		turnoBase = turnoRepository.findByIdForUpdateConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));
		if (!cancha.isActivo()) {
			throw new ReglaNegocioException("La cancha está desactivada y no permite reprogramar turnos.");
		}

		CanchaDeporte canchaDeporte = buscarCanchaDeporteActivo(cancha.getId(), form.deporteId());
		if (canchaDeporte == null) {
			throw new ReglaNegocioException("El deporte elegido no está habilitado en esta cancha.");
		}

		if (form.conIluminacionActiva() && !cancha.isIluminacion()) {
			throw new ReglaNegocioException("Esta cancha no cuenta con iluminación nocturna habilitada.");
		}

		int bloques = Math.max(1, Math.min(form.bloquesConsecutivos(), MAX_BLOQUES_CONSECUTIVOS));
		int duracionTotal = canchaDeporte.getDuracionTurnoMinutos() * bloques;
		boolean conIluminacion = form.conIluminacionActiva() && cancha.isIluminacion();
		BigDecimal nuevoPrecioBase = canchaDeporte.getPrecioTurno()
			.multiply(BigDecimal.valueOf(bloques))
			.setScale(2, RoundingMode.HALF_UP);
		BigDecimal nuevoMontoIluminacion = calcularMontoIluminacion(cancha, conIluminacion, bloques);
		BigDecimal nuevoPrecioLista = nuevoPrecioBase.add(nuevoMontoIluminacion).setScale(2, RoundingMode.HALF_UP);

		List<Turno> objetivos;
		if (form.aplicarAFuturosActivo() && turnoBase.isEsSemanal() && turnoBase.getSerieId() != null && turnoBase.getOrdenSerie() != null) {
			objetivos = turnoRepository.findFuturosActivosDeSerie(
				turnoBase.getSerieId(),
				turnoBase.getOrdenSerie(),
				EstadoTurno.CANCELADO
			);
		} else {
			objetivos = List.of(turnoBase);
		}

		for (Turno objetivo : objetivos) {
			if (esTurnoFinalizado(objetivo, ahora) && !puedeModificarOCancelarFinalizado(rolUsuario)) {
				throw new ReglaNegocioException(
					"El turno del " + objetivo.getFechaOperativa().format(FORMATO_FECHA)
						+ " ya finalizó y no puede modificarse."
				);
			}
			BigDecimal nuevoPrecioFinal = nuevoPrecioLista.subtract(objetivo.getDescuentoAplicado());
			if (nuevoPrecioFinal.compareTo(objetivo.getMontoPagado()) < 0) {
				throw new ReglaNegocioException(
					"El nuevo precio ($" + nuevoPrecioFinal + ") no puede ser inferior al monto ya cobrado ($"
						+ objetivo.getMontoPagado() + ") en el turno del "
						+ objetivo.getFechaOperativa().format(FORMATO_FECHA) + "."
				);
			}
		}

		Set<Long> excluirIds = new HashSet<>();
		for (Turno objetivo : objetivos) {
			excluirIds.add(objetivo.getId());
		}

		long deltaDias = ChronoUnit.DAYS.between(turnoBase.getFechaOperativa(), form.fechaOperativa());
		Map<DayOfWeek, HorarioCancha> horariosPorDia = cargarMapaHorarios(cancha.getId());
		List<IntervaloConfirmado> nuevosIntervalos = new ArrayList<>(objetivos.size());

		for (Turno objetivo : objetivos) {
			LocalDate nuevaFecha = objetivo.getFechaOperativa().plusDays(deltaDias);
			ResultadoValidacionIntervalo validacion = validarIntervalo(
				cancha.getId(),
				nuevaFecha,
				form.horaInicio(),
				duracionTotal,
				horariosPorDia,
				excluirIds
			);
			LocalDateTime inicioReal = validacion.inicioReal();
			LocalDateTime finReal = validacion.finReal();
			if (!validacion.valido() || inicioReal == null || finReal == null) {
				String prefijo = objetivos.size() > 1
					? "Fecha " + nuevaFecha.format(FORMATO_FECHA) + ": "
					: "";
				throw new ReglaNegocioException(prefijo + validacion.motivoError());
			}
			if (!finReal.isAfter(ahora) && !puedeReservarEnPasado(rolUsuario)) {
				throw new ReglaNegocioException(
					"No podés mover un turno a una fecha u horario ya finalizado."
				);
			}
			nuevosIntervalos.add(new IntervaloConfirmado(nuevaFecha, inicioReal, finReal));
		}

		for (int i = 0; i < objetivos.size(); i++) {
			Turno objetivo = objetivos.get(i);
			IntervaloConfirmado intervalo = nuevosIntervalos.get(i);
			objetivo.setFechaOperativa(intervalo.fechaOperativa());
			objetivo.setInicio(intervalo.inicio());
			objetivo.setFin(intervalo.fin());
			objetivo.setDeporte(canchaDeporte.getDeporte());
			objetivo.setBloquesConsecutivos(bloques);
			objetivo.setDuracionMinutos(duracionTotal);
			objetivo.actualizarTarifa(nuevoPrecioLista, conIluminacion, nuevoMontoIluminacion);
			if (objetivo.getId().equals(turnoBase.getId())) {
				objetivo.setObservaciones(form.observaciones());
			}
			turnoRepository.save(objetivo);
		}

		return objetivos.size();
	}

	@Override
	@Transactional
	public int extenderSerie(Long turnoId, TurnoExtenderSerieForm form, RolUsuario rolUsuario) {
		LocalDateTime ahora = LocalDateTime.now();
		Turno turnoReferencia = turnoRepository.findByIdConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));

		if (!turnoReferencia.isEsSemanal() || turnoReferencia.getSerieId() == null) {
			throw new ReglaNegocioException("Solo se pueden extender turnos pertenecientes a una serie semanal.");
		}

		int semanasAdicionales = form.cantidadSemanas() != null ? form.cantidadSemanas() : 0;
		if (semanasAdicionales < 1 || semanasAdicionales > MAX_SEMANAS_SERIE) {
			throw new ReglaNegocioException("Indicá entre 1 y " + MAX_SEMANAS_SERIE + " semanas para extender la serie.");
		}

		Cancha cancha = canchaRepository.findByIdForUpdate(turnoReferencia.getCancha().getId())
			.orElseThrow(() -> new ReglaNegocioException("La cancha de la serie no existe."));
		if (!cancha.isActivo()) {
			throw new ReglaNegocioException("La cancha está desactivada y no permite extender la serie.");
		}

		CanchaDeporte canchaDeporte = buscarCanchaDeporteActivo(cancha.getId(), turnoReferencia.getDeporte().getId());
		if (canchaDeporte == null) {
			throw new ReglaNegocioException("El deporte de la serie ya no está habilitado en esta cancha.");
		}

		List<Turno> todosSerie = turnoRepository.findBySerieIdOrderByOrdenSerieAsc(turnoReferencia.getSerieId());
		Turno ultimoActivo = todosSerie.stream()
			.filter(t -> t.getEstado() != EstadoTurno.CANCELADO)
			.max(Comparator.comparing(Turno::getFechaOperativa))
			.orElseThrow(() -> new ReglaNegocioException("La serie no tiene fechas activas para extender."));

		int ultimoOrden = todosSerie.stream()
			.map(Turno::getOrdenSerie)
			.filter(o -> o != null)
			.max(Integer::compareTo)
			.orElse(todosSerie.size());

		int bloques = ultimoActivo.getBloquesConsecutivos();
		int duracionTotal = canchaDeporte.getDuracionTurnoMinutos() * bloques;
		boolean conIluminacion = ultimoActivo.isConIluminacion() && cancha.isIluminacion();
		BigDecimal precioBase = canchaDeporte.getPrecioTurno()
			.multiply(BigDecimal.valueOf(bloques))
			.setScale(2, RoundingMode.HALF_UP);
		BigDecimal montoIluminacion = calcularMontoIluminacion(cancha, conIluminacion, bloques);
		BigDecimal precioLista = precioBase.add(montoIluminacion).setScale(2, RoundingMode.HALF_UP);
		LocalTime horaInicio = ultimoActivo.getInicio().toLocalTime();
		Map<DayOfWeek, HorarioCancha> horariosPorDia = cargarMapaHorarios(cancha.getId());

		List<IntervaloConfirmado> nuevosIntervalos = new ArrayList<>(semanasAdicionales);
		for (int i = 1; i <= semanasAdicionales; i++) {
			LocalDate nuevaFecha = ultimoActivo.getFechaOperativa().plusWeeks(i);
			ResultadoValidacionIntervalo validacion = validarIntervalo(
				cancha.getId(),
				nuevaFecha,
				horaInicio,
				duracionTotal,
				horariosPorDia,
				Set.of()
			);
			LocalDateTime inicioReal = validacion.inicioReal();
			LocalDateTime finReal = validacion.finReal();
			if (!validacion.valido() || inicioReal == null || finReal == null) {
				throw new ReglaNegocioException(
					"No se pudo extender la serie. Conflicto en la fecha "
						+ nuevaFecha.format(FORMATO_FECHA) + ": " + validacion.motivoError()
				);
			}
			if (!finReal.isAfter(ahora) && !puedeReservarEnPasado(rolUsuario)) {
				throw new ReglaNegocioException(
					"La fecha " + nuevaFecha.format(FORMATO_FECHA)
						+ " ya finalizó. Solo un Encargado o Super Administrador puede extender sobre fechas pasadas."
				);
			}
			nuevosIntervalos.add(new IntervaloConfirmado(nuevaFecha, inicioReal, finReal));
		}

		int nuevoTotalSerie = ultimoOrden + semanasAdicionales;
		for (Turno existente : todosSerie) {
			existente.setTotalSerie(nuevoTotalSerie);
			turnoRepository.save(existente);
		}

		for (int i = 0; i < nuevosIntervalos.size(); i++) {
			IntervaloConfirmado intervalo = nuevosIntervalos.get(i);
			Turno nuevo = new Turno(
				cancha,
				canchaDeporte.getDeporte(),
				ultimoActivo.getCliente(),
				intervalo.fechaOperativa(),
				intervalo.inicio(),
				intervalo.fin(),
				bloques,
				duracionTotal,
				conIluminacion,
				precioLista,
				montoIluminacion,
				true,
				turnoReferencia.getSerieId(),
				ultimoOrden + i + 1,
				nuevoTotalSerie,
				ultimoActivo.getObservaciones()
			);
			turnoRepository.save(nuevo);
		}

		return semanasAdicionales;
	}

	@Override
	@Transactional
	public int cancelar(Long turnoId, TurnoCancelarForm form, Long usuarioId, RolUsuario rolUsuario) {
		LocalDateTime ahora = LocalDateTime.now();
		Turno turno = turnoRepository.findByIdConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));
		canchaRepository.findByIdForUpdate(turno.getCancha().getId())
			.orElseThrow(() -> new ReglaNegocioException("La cancha del turno no existe."));
		turno = turnoRepository.findByIdForUpdateConDetalle(turnoId)
			.orElseThrow(() -> new ReglaNegocioException("El turno no existe."));
		if (turno.getEstado() == EstadoTurno.CANCELADO) {
			throw new ReglaNegocioException("Este turno ya se encuentra cancelado.");
		}
		if (esTurnoFinalizado(turno, ahora) && !puedeModificarOCancelarFinalizado(rolUsuario)) {
			throw new ReglaNegocioException(
				"Este turno ya finalizó y quedó en solo lectura operativa. Solo un Super Administrador puede modificarlo o cancelarlo por corrección administrativa."
			);
		}

		boolean tienePagos = turno.getMontoPagado().compareTo(BigDecimal.ZERO) > 0;
		if (tienePagos) {
			boolean puedeResolverPagos = rolUsuario == RolUsuario.SUPER_ADMIN || rolUsuario == RolUsuario.ENCARGADO;
			if (!puedeResolverPagos) {
				throw new ReglaNegocioException(
					"Solo un Encargado o Super Administrador puede cancelar turnos que tienen señas o pagos registrados."
				);
			}
			String accion = form.accionPago() != null ? form.accionPago().trim().toUpperCase() : "";
			if ("REEMBOLSAR".equals(accion)) {
				MedioPago medio = form.medioReembolso() != null ? form.medioReembolso() : MedioPago.EFECTIVO;
				pagoService.registrarReembolsoCancelacion(
					turno,
					usuarioId,
					medio,
					form.aliasReembolsoId(),
					form.motivo()
				);
			} else if ("RETENER".equals(accion)) {
				turno.marcarCanceladoSinReembolso();
			} else {
				throw new ReglaNegocioException(
					"Este turno tiene pagos registrados: debés elegir explícitamente si retener el monto o reembolsarlo."
				);
			}
		} else {
			turno.marcarCanceladoSinReembolso();
		}

		if (form.motivo() != null && !form.motivo().isBlank()) {
			String notaActual = turno.getObservaciones();
			String notaCancelacion = "Cancelación: " + form.motivo().trim();
			turno.setObservaciones(notaActual == null ? notaCancelacion : notaActual + " | " + notaCancelacion);
		}
		turnoRepository.save(turno);

		int cancelados = 1;
		if (form.cancelarFuturosActivo() && turno.isEsSemanal() && turno.getSerieId() != null && turno.getOrdenSerie() != null) {
			List<Turno> futuros = turnoRepository.findFuturosActivosDeSerie(
				turno.getSerieId(),
				turno.getOrdenSerie() + 1,
				EstadoTurno.CANCELADO
			);
			for (Turno futuro : futuros) {
				if (esTurnoFinalizado(futuro, ahora) && !puedeModificarOCancelarFinalizado(rolUsuario)) {
					throw new ReglaNegocioException(
						"El turno del " + futuro.getFechaOperativa().format(FORMATO_FECHA)
							+ " ya finalizó y no puede cancelarse."
					);
				}
				if (futuro.getMontoPagado().compareTo(BigDecimal.ZERO) > 0) {
					throw new ReglaNegocioException(
						"El turno futuro del " + futuro.getFechaOperativa().format(FORMATO_FECHA)
							+ " ya registra pagos ($" + futuro.getMontoPagado()
							+ "). Cancelalo individualmente para decidir retención o reembolso."
					);
				}
				futuro.marcarCanceladoSinReembolso();
				turnoRepository.save(futuro);
				cancelados++;
			}
		}

		return cancelados;
	}

	@Override
	@Transactional(readOnly = true)
	public long contarTurnosActivosDeHoy() {
		return turnoRepository.countByFechaOperativaAndEstadoNot(LocalDate.now(), EstadoTurno.CANCELADO);
	}

	private boolean puedeReservarEnPasado(RolUsuario rolUsuario) {
		return rolUsuario == RolUsuario.ENCARGADO || rolUsuario == RolUsuario.SUPER_ADMIN;
	}

	private boolean puedeModificarOCancelarFinalizado(RolUsuario rolUsuario) {
		return rolUsuario == RolUsuario.SUPER_ADMIN;
	}

	private boolean esTurnoFinalizado(Turno turno, LocalDateTime ahora) {
		return turno.getEstado() != EstadoTurno.CANCELADO
			&& (!turno.getFin().isAfter(ahora) || turno.getEstado() == EstadoTurno.COMPLETADO);
	}

	private String resolverEstadoVisual(Turno turno, LocalDateTime ahora) {
		if (turno.getEstado() == EstadoTurno.CANCELADO) {
			return "Cancelado";
		}
		if (esTurnoFinalizado(turno, ahora)) {
			return "Finalizado";
		}
		if (!turno.getInicio().isAfter(ahora)) {
			return "En curso";
		}
		return turno.getMontoPagado().compareTo(BigDecimal.ZERO) > 0 ? "Confirmado" : "Reservado";
	}

	private Cancha seleccionarCanchaHabilitada(List<Cancha> canchasActivas, @Nullable Long canchaId) {
		if (canchaId == null) {
			return canchasActivas.getFirst();
		}
		return canchasActivas.stream()
			.filter(c -> c.getId().equals(canchaId))
			.findFirst()
			.orElse(canchasActivas.getFirst());
	}

	private List<DeporteCanchaOpcionView> mapearDeportesActivos(Long canchaId) {
		return canchaDeporteRepository.findActivosConDeporteByCanchaIdIn(List.of(canchaId)).stream()
			.map(cd -> new DeporteCanchaOpcionView(
				cd.getDeporte().getId(),
				cd.getDeporte().getNombre(),
				cd.getDuracionTurnoMinutos(),
				cd.getPrecioTurno(),
				true
			))
			.toList();
	}

	@Nullable
	private CanchaDeporte buscarCanchaDeporteActivo(Long canchaId, Long deporteId) {
		return canchaDeporteRepository.findActivosConDeporteByCanchaIdIn(List.of(canchaId)).stream()
			.filter(cd -> cd.getDeporte().getId().equals(deporteId))
			.findFirst()
			.orElse(null);
	}

	private Map<DayOfWeek, HorarioCancha> cargarMapaHorarios(Long canchaId) {
		Map<DayOfWeek, HorarioCancha> mapa = new EnumMap<>(DayOfWeek.class);
		for (HorarioCancha h : horarioCanchaRepository.findByCanchaId(canchaId)) {
			mapa.put(h.getDiaSemana(), h);
		}
		return mapa;
	}

	private RangoGrilla calcularRangoGrilla(Collection<HorarioCancha> horarios, List<Turno> turnosVentana) {
		int minApertura = Integer.MAX_VALUE;
		int maxCierre = Integer.MIN_VALUE;

		for (HorarioCancha h : horarios) {
			if (h.isCerrado() || h.getHoraApertura() == null || h.getHoraCierre() == null) {
				continue;
			}
			int aperturaMin = aMinutosDia(h.getHoraApertura());
			int cierreMin = calcularMinutoCierreOperativo(h.getHoraApertura(), h.getHoraCierre());
			minApertura = Math.min(minApertura, (aperturaMin / INTERVALO_GRILLA_MINUTOS) * INTERVALO_GRILLA_MINUTOS);
			int cierreRedondeado = ((cierreMin + INTERVALO_GRILLA_MINUTOS - 1) / INTERVALO_GRILLA_MINUTOS)
				* INTERVALO_GRILLA_MINUTOS;
			maxCierre = Math.max(maxCierre, cierreRedondeado);
		}

		for (Turno t : turnosVentana) {
			int inicioMin = (int) Duration.between(t.getFechaOperativa().atStartOfDay(), t.getInicio()).toMinutes();
			int finMin = (int) Duration.between(t.getFechaOperativa().atStartOfDay(), t.getFin()).toMinutes();
			minApertura = Math.min(minApertura, Math.floorDiv(inicioMin, INTERVALO_GRILLA_MINUTOS) * INTERVALO_GRILLA_MINUTOS);
			int finRedondeado = ((finMin + INTERVALO_GRILLA_MINUTOS - 1) / INTERVALO_GRILLA_MINUTOS)
				* INTERVALO_GRILLA_MINUTOS;
			maxCierre = Math.max(maxCierre, finRedondeado);
		}

		if (minApertura == Integer.MAX_VALUE || maxCierre <= minApertura) {
			return new RangoGrilla(0, 0);
		}
		return new RangoGrilla(minApertura, maxCierre);
	}

	private List<ColumnaHorarioView> construirColumnasHorario(RangoGrilla rango) {
		if (!rango.tieneFranja()) {
			return List.of();
		}
		List<ColumnaHorarioView> columnas = new ArrayList<>();
		for (int m = rango.minApertura(); m < rango.maxCierre(); m += INTERVALO_GRILLA_MINUTOS) {
			int mod = Math.floorMod(m, 1440);
			LocalTime hora = LocalTime.of(mod / 60, mod % 60);
			columnas.add(new ColumnaHorarioView(
				hora,
				hora.format(FORMATO_HORA),
				m >= 1440,
				(mod % 60) == 0
			));
		}
		return columnas;
	}

	private FilaDiaAgendaView construirFilaDia(
		LocalDate fecha,
		LocalDate hoy,
		LocalDateTime ahora,
		@Nullable HorarioCancha horarioDia,
		RangoGrilla rangoGrilla,
		List<ColumnaHorarioView> columnas,
		List<Turno> turnosDia,
		int maxDuracionMinutos,
		ResumenSeries resumenSeries
	) {
		LocalTime aperturaDia = horarioDia != null ? horarioDia.getHoraApertura() : null;
		LocalTime cierreDia = horarioDia != null ? horarioDia.getHoraCierre() : null;
		boolean cerrado = horarioDia == null
			|| horarioDia.isCerrado()
			|| aperturaDia == null
			|| cierreDia == null;

		String diaEtiqueta = etiquetaDiaCorto(fecha.getDayOfWeek());
		String fechaCorta = fecha.format(FORMATO_FECHA_CORTA);

		if ((cerrado && turnosDia.isEmpty()) || !rangoGrilla.tieneFranja()) {
			return new FilaDiaAgendaView(
				fecha,
				diaEtiqueta,
				fechaCorta,
				fecha.equals(hoy),
				true,
				"Cerrado",
				0,
				List.of(CeldaAgendaView.cerrado(columnas.size()))
			);
		}

		int aperturaDiaMin;
		int cierreDiaMin;
		String resumenHorario;
		if (cerrado) {
			aperturaDiaMin = Integer.MAX_VALUE;
			cierreDiaMin = Integer.MIN_VALUE;
			resumenHorario = "Cerrado (con turnos previos)";
		} else {
			aperturaDiaMin = aMinutosDia(aperturaDia);
			cierreDiaMin = calcularMinutoCierreOperativo(aperturaDia, cierreDia);
			boolean cruzaMedianoche = cierreDiaMin > 1440;
			resumenHorario = aperturaDia.format(FORMATO_HORA) + " a " + cierreDia.format(FORMATO_HORA)
				+ (cruzaMedianoche ? " (+1)" : "");
		}

		int totalCols = columnas.size();
		Map<Integer, TurnoUbicado> turnosPorColInicio = new HashMap<>();
		for (Turno turno : turnosDia) {
			long inicioMinDesdeDia = Duration.between(fecha.atStartOfDay(), turno.getInicio()).toMinutes();
			int colInicio = (int) Math.floor((inicioMinDesdeDia - rangoGrilla.minApertura()) / (double) INTERVALO_GRILLA_MINUTOS);
			colInicio = Math.max(0, Math.min(colInicio, totalCols - 1));
			while (turnosPorColInicio.containsKey(colInicio) && colInicio < totalCols - 1) {
				colInicio++;
			}
			int colspan = Math.max(1, (int) Math.ceil(turno.getDuracionMinutos() / (double) INTERVALO_GRILLA_MINUTOS));
			colspan = Math.min(colspan, totalCols - colInicio);
			turnosPorColInicio.put(colInicio, new TurnoUbicado(turno, colspan));
		}

		List<CeldaAgendaView> celdas = new ArrayList<>();
		int col = 0;
		while (col < totalCols) {
			TurnoUbicado ubicado = turnosPorColInicio.get(col);
			if (ubicado != null) {
				Turno t = ubicado.turno();
				Integer maxOrden = t.getSerieId() != null ? resumenSeries.maxOrdenPorSerie().get(t.getSerieId()) : null;
				int activosSerie = t.getSerieId() != null ? resumenSeries.activosPorSerie().getOrDefault(t.getSerieId(), 0) : 0;
				boolean esUltima = t.isEsSemanal()
					&& t.getSerieId() != null
					&& t.getOrdenSerie() != null
					&& t.getOrdenSerie().equals(maxOrden);
				String rangoTexto = t.getInicio().toLocalTime().format(FORMATO_HORA)
					+ "–" + t.getFin().toLocalTime().format(FORMATO_HORA);
				boolean turnoFinalizado = esTurnoFinalizado(t, ahora);
				String estadoVisual = resolverEstadoVisual(t, ahora);
				celdas.add(CeldaAgendaView.ocupado(
					ubicado.colspan(),
					t.getId(),
					t.getCliente().getNombreCompleto(),
					t.getDeporte().getNombre(),
					rangoTexto,
					t.getEstado(),
					estadoVisual,
					turnoFinalizado,
					t.getEstadoPago(),
					t.getSaldoPendiente(),
					t.isConIluminacion(),
					t.isEsSemanal(),
					esUltima,
					t.getOrdenSerie(),
					t.getTotalSerie(),
					activosSerie
				));
				col += ubicado.colspan();
				continue;
			}

			int slotMinInicio = rangoGrilla.minApertura() + (col * INTERVALO_GRILLA_MINUTOS);
			int slotMinFin = slotMinInicio + INTERVALO_GRILLA_MINUTOS;
			ColumnaHorarioView colView = columnas.get(col);

			if (cerrado || slotMinInicio < aperturaDiaMin || slotMinFin > cierreDiaMin) {
				celdas.add(CeldaAgendaView.fueraHorario(colView.hora(), colView.etiqueta()));
			} else {
				LocalDateTime slotInicioReal = fecha.atStartOfDay().plusMinutes(slotMinInicio);
				LocalDateTime slotFinReal = fecha.atStartOfDay().plusMinutes(slotMinFin);
				LocalDateTime finMaximoPosible = slotInicioReal.plusMinutes(maxDuracionMinutos);
				boolean slotPasado = !finMaximoPosible.isAfter(ahora);
				boolean slotEnCurso = !slotFinReal.isAfter(ahora) && finMaximoPosible.isAfter(ahora);
				celdas.add(CeldaAgendaView.libre(colView.hora(), colView.etiqueta(), slotPasado, slotEnCurso));
			}
			col++;
		}

		return new FilaDiaAgendaView(
			fecha,
			diaEtiqueta,
			fechaCorta,
			fecha.equals(hoy),
			cerrado,
			resumenHorario,
			turnosDia.size(),
			celdas
		);
	}

	private ResultadoValidacionIntervalo validarIntervalo(
		Long canchaId,
		LocalDate fechaOperativa,
		LocalTime horaInicio,
		int duracionMinutos,
		Map<DayOfWeek, HorarioCancha> horariosPorDia,
		Set<Long> excluirTurnoIds
	) {
		if (horaInicio.getMinute() % INTERVALO_GRILLA_MINUTOS != 0) {
			return ResultadoValidacionIntervalo.error(
				"La hora de inicio debe coincidir con intervalos de 15 minutos (:00, :15, :30 o :45)."
			);
		}

		HorarioCancha horarioDia = horariosPorDia.get(fechaOperativa.getDayOfWeek());
		LocalTime apertura = horarioDia != null ? horarioDia.getHoraApertura() : null;
		LocalTime cierre = horarioDia != null ? horarioDia.getHoraCierre() : null;
		if (horarioDia == null || horarioDia.isCerrado() || apertura == null || cierre == null) {
			return ResultadoValidacionIntervalo.error(
				"La cancha permanece cerrada los días " + etiquetaDiaLargo(fechaOperativa.getDayOfWeek())
					+ " (" + fechaOperativa.format(FORMATO_FECHA) + ")."
			);
		}

		boolean cruzaMedianoche = !cierre.isAfter(apertura);

		LocalDateTime aperturaDt = fechaOperativa.atTime(apertura);
		LocalDateTime cierreDt = cruzaMedianoche
			? fechaOperativa.plusDays(1).atTime(cierre)
			: fechaOperativa.atTime(cierre);

		LocalDateTime inicioReal = (cruzaMedianoche && horaInicio.isBefore(apertura))
			? fechaOperativa.plusDays(1).atTime(horaInicio)
			: fechaOperativa.atTime(horaInicio);
		LocalDateTime finReal = inicioReal.plusMinutes(duracionMinutos);
		boolean finalizaDiaSiguiente = finReal.toLocalDate().isAfter(fechaOperativa);

		if (inicioReal.isBefore(aperturaDt)) {
			return ResultadoValidacionIntervalo.errorConFin(
				"La cancha abre a las " + apertura.format(FORMATO_HORA) + " los días "
					+ etiquetaDiaLargo(fechaOperativa.getDayOfWeek()) + ". No se puede agendar a las "
					+ horaInicio.format(FORMATO_HORA) + ".",
				inicioReal,
				finReal,
				finalizaDiaSiguiente
			);
		}

		if (finReal.isAfter(cierreDt)) {
			long minHastaCierre = Duration.between(inicioReal, cierreDt).toMinutes();
			String cierreTexto = cierre.format(FORMATO_HORA) + (cruzaMedianoche ? " del día siguiente" : "");
			if (minHastaCierre <= 0) {
				return ResultadoValidacionIntervalo.errorConFin(
					"El horario elegido (" + horaInicio.format(FORMATO_HORA)
						+ ") queda fuera del horario de funcionamiento de la cancha (cierra a las " + cierreTexto + ").",
					inicioReal,
					finReal,
					finalizaDiaSiguiente
				);
			}
			return ResultadoValidacionIntervalo.errorConFin(
				"No alcanza el tiempo antes del cierre de la cancha (" + cierreTexto + "): solo quedan "
					+ minHastaCierre + " min disponibles y el turno requiere " + duracionMinutos
					+ " min (finalizaría a las " + finReal.toLocalTime().format(FORMATO_HORA) + ").",
				inicioReal,
				finReal,
				finalizaDiaSiguiente
			);
		}

		List<Turno> conflictos = excluirTurnoIds.isEmpty()
			? turnoRepository.findSolapamientos(canchaId, inicioReal, finReal, EstadoTurno.CANCELADO)
			: turnoRepository.findSolapamientosExcluyendo(canchaId, inicioReal, finReal, excluirTurnoIds, EstadoTurno.CANCELADO);

		if (!conflictos.isEmpty()) {
			Turno choque = conflictos.getFirst();
			if (!choque.getInicio().isBefore(inicioReal)) {
				long minDisponibles = Duration.between(inicioReal, choque.getInicio()).toMinutes();
				if (minDisponibles == 0) {
					return ResultadoValidacionIntervalo.errorConFin(
						"Ya existe un turno reservado de " + choque.getInicio().toLocalTime().format(FORMATO_HORA)
							+ " a " + choque.getFin().toLocalTime().format(FORMATO_HORA)
							+ " (" + choque.getDeporte().getNombre() + " · " + choque.getCliente().getNombreCompleto() + ").",
						inicioReal,
						finReal,
						finalizaDiaSiguiente
					);
				}
				return ResultadoValidacionIntervalo.errorConFin(
					"No hay tiempo suficiente antes del próximo turno: inicia a las "
						+ choque.getInicio().toLocalTime().format(FORMATO_HORA)
						+ " y solo hay " + minDisponibles + " min disponibles (el turno requiere "
						+ duracionMinutos + " min y finalizaría a las "
						+ finReal.toLocalTime().format(FORMATO_HORA) + ").",
					inicioReal,
					finReal,
					finalizaDiaSiguiente
				);
			}
			return ResultadoValidacionIntervalo.errorConFin(
				"El horario elegido se superpone con un turno existente de "
					+ choque.getInicio().toLocalTime().format(FORMATO_HORA) + " a "
					+ choque.getFin().toLocalTime().format(FORMATO_HORA)
					+ " (" + choque.getCliente().getNombreCompleto() + ").",
				inicioReal,
				finReal,
				finalizaDiaSiguiente
			);
		}

		return ResultadoValidacionIntervalo.ok(inicioReal, finReal, finalizaDiaSiguiente);
	}

	private BigDecimal resolverMontoInicial(TurnoReservaForm form, BigDecimal precioLista) {
		String modalidad = form.modalidadPago() != null ? form.modalidadPago().trim().toUpperCase() : "SIN_PAGO";
		return switch (modalidad) {
			case "TOTAL" -> precioLista;
			case "SENA_SUGERIDA" -> {
				BigDecimal porcentaje = complejoService.obtenerFormularioConfiguracion().porcentajeSenaSugerido();
				yield calcularSenaSugerida(precioLista, porcentaje);
			}
			case "MONTO_LIBRE" -> {
				if (form.montoInicial() == null || form.montoInicial().compareTo(BigDecimal.ZERO) <= 0) {
					throw new ReglaNegocioException("Ingresá un monto de seña o pago mayor a $0,00.");
				}
				BigDecimal monto = form.montoInicial().setScale(2, RoundingMode.HALF_UP);
				if (monto.compareTo(precioLista) > 0) {
					String detalleSerie = form.esSemanalActivo()
						? " En turnos semanales el cobro inicial se aplica solo sobre la 1.ª fecha."
						: "";
					throw new ReglaNegocioException(
						"El monto ingresado ($" + monto + ") supera el valor del turno ($" + precioLista + ")." + detalleSerie
					);
				}
				yield monto;
			}
			default -> BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		};
	}

	private BigDecimal calcularSenaSugerida(BigDecimal precioTotal, BigDecimal porcentajeSena) {
		return precioTotal.multiply(porcentajeSena)
			.divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
	}

	private ResumenSeries calcularResumenActivoPorSeries(List<Turno> turnos) {
		Set<String> serieIds = new HashSet<>();
		for (Turno t : turnos) {
			if (t.isEsSemanal() && t.getSerieId() != null) {
				serieIds.add(t.getSerieId());
			}
		}
		if (serieIds.isEmpty()) {
			return new ResumenSeries(Map.of(), Map.of());
		}
		Map<String, Integer> maxOrden = new HashMap<>();
		Map<String, Integer> activos = new HashMap<>();
		for (Object[] fila : turnoRepository.findResumenActivoPorSeries(serieIds, EstadoTurno.CANCELADO)) {
			String serieId = (String) fila[0];
			Integer max = (Integer) fila[1];
			Long count = (Long) fila[2];
			if (serieId != null) {
				if (max != null) {
					maxOrden.put(serieId, max);
				}
				if (count != null) {
					activos.put(serieId, count.intValue());
				}
			}
		}
		return new ResumenSeries(maxOrden, activos);
	}

	private BigDecimal calcularMontoIluminacion(Cancha cancha, boolean conIluminacion, int bloques) {
		if (!conIluminacion || !cancha.isIluminacion()) {
			return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
		}
		return cancha.getCostoIluminacion()
			.multiply(BigDecimal.valueOf(bloques))
			.setScale(2, RoundingMode.HALF_UP);
	}

	private CanchaSelectorView aSelectorView(Cancha cancha) {
		return new CanchaSelectorView(
			cancha.getId(),
			cancha.getNombre(),
			cancha.getTipoSuperficie().getEtiqueta(),
			cancha.isTechada(),
			cancha.isIluminacion(),
			cancha.getCostoIluminacion()
		);
	}

	private static int aMinutosDia(LocalTime hora) {
		return (hora.getHour() * 60) + hora.getMinute();
	}

	private static int calcularMinutoCierreOperativo(LocalTime apertura, LocalTime cierre) {
		int aperturaMin = aMinutosDia(apertura);
		int cierreMin = aMinutosDia(cierre);
		return cierreMin <= aperturaMin ? cierreMin + 1440 : cierreMin;
	}

	private static String etiquetaDiaCorto(DayOfWeek dia) {
		return switch (dia) {
			case MONDAY -> "Lun";
			case TUESDAY -> "Mar";
			case WEDNESDAY -> "Mié";
			case THURSDAY -> "Jue";
			case FRIDAY -> "Vie";
			case SATURDAY -> "Sáb";
			case SUNDAY -> "Dom";
		};
	}

	private static String etiquetaDiaLargo(DayOfWeek dia) {
		return switch (dia) {
			case MONDAY -> "Lunes";
			case TUESDAY -> "Martes";
			case WEDNESDAY -> "Miércoles";
			case THURSDAY -> "Jueves";
			case FRIDAY -> "Viernes";
			case SATURDAY -> "Sábado";
			case SUNDAY -> "Domingo";
		};
	}

	private record ResumenSeries(Map<String, Integer> maxOrdenPorSerie, Map<String, Integer> activosPorSerie) {
	}

	private record RangoGrilla(int minApertura, int maxCierre) {
		boolean tieneFranja() {
			return maxCierre > minApertura;
		}
	}

	private record TurnoUbicado(Turno turno, int colspan) {
	}

	private record IntervaloConfirmado(LocalDate fechaOperativa, LocalDateTime inicio, LocalDateTime fin) {
	}

	private record ResultadoValidacionIntervalo(
		boolean valido,
		@Nullable String motivoError,
		@Nullable LocalDateTime inicioReal,
		@Nullable LocalDateTime finReal,
		boolean finalizaDiaSiguiente
	) {
		static ResultadoValidacionIntervalo ok(LocalDateTime inicio, LocalDateTime fin, boolean diaSig) {
			return new ResultadoValidacionIntervalo(true, null, inicio, fin, diaSig);
		}

		static ResultadoValidacionIntervalo error(String motivo) {
			return new ResultadoValidacionIntervalo(false, motivo, null, null, false);
		}

		static ResultadoValidacionIntervalo errorConFin(
			String motivo,
			LocalDateTime inicio,
			LocalDateTime fin,
			boolean diaSig
		) {
			return new ResultadoValidacionIntervalo(false, motivo, inicio, fin, diaSig);
		}
	}

}
