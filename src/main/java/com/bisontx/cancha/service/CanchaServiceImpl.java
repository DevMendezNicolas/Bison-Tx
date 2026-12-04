package com.bisontx.cancha.service;

import com.bisontx.cancha.model.dto.CanchaDeporteFormItem;
import com.bisontx.cancha.model.dto.CanchaDeporteResumenView;
import com.bisontx.cancha.model.dto.CanchaFiltro;
import com.bisontx.cancha.model.dto.CanchaForm;
import com.bisontx.cancha.model.dto.CanchaResumenView;
import com.bisontx.cancha.model.dto.DeporteOpcionView;
import com.bisontx.cancha.model.dto.HorarioDiaFormItem;
import com.bisontx.cancha.model.entity.Cancha;
import com.bisontx.cancha.model.entity.CanchaDeporte;
import com.bisontx.cancha.model.entity.HorarioCancha;
import com.bisontx.cancha.model.entity.ModoHorarioCancha;
import com.bisontx.cancha.model.entity.TipoSuperficie;
import com.bisontx.cancha.repository.CanchaDeporteRepository;
import com.bisontx.cancha.repository.CanchaRepository;
import com.bisontx.cancha.repository.HorarioCanchaRepository;
import com.bisontx.deporte.model.entity.Deporte;
import com.bisontx.deporte.repository.DeporteRepository;
import com.bisontx.exception.ReglaNegocioException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CanchaServiceImpl implements CanchaService {

	private static final int MAX_PAGE_SIZE = 50;
	private static final int DURACION_MINIMA_MINUTOS = 15;
	private static final int DURACION_MAXIMA_MINUTOS = 360;
	private static final LocalTime APERTURA_DEFAULT = LocalTime.of(9, 0);
	private static final LocalTime CIERRE_DEFAULT = LocalTime.of(23, 0);
	private static final DateTimeFormatter HORA_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

	private final CanchaRepository canchaRepository;
	private final CanchaDeporteRepository canchaDeporteRepository;
	private final HorarioCanchaRepository horarioCanchaRepository;
	private final DeporteRepository deporteRepository;

	public CanchaServiceImpl(
		CanchaRepository canchaRepository,
		CanchaDeporteRepository canchaDeporteRepository,
		HorarioCanchaRepository horarioCanchaRepository,
		DeporteRepository deporteRepository
	) {
		this.canchaRepository = canchaRepository;
		this.canchaDeporteRepository = canchaDeporteRepository;
		this.horarioCanchaRepository = horarioCanchaRepository;
		this.deporteRepository = deporteRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<CanchaResumenView> listarPaginado(CanchaFiltro filtro, Pageable pageable) {
		int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
		int pageNumber = Math.max(pageable.getPageNumber(), 0);
		Pageable pageableSeguro = PageRequest.of(pageNumber, size, pageable.getSort());

		Page<Cancha> paginaEntidades = canchaRepository.buscarPaginado(filtro, pageableSeguro);
		if (paginaEntidades.isEmpty()) {
			return new PageImpl<>(List.of(), paginaEntidades.getPageable(), paginaEntidades.getTotalElements());
		}

		List<Long> canchaIds = paginaEntidades.getContent().stream()
			.map(Cancha::getId)
			.toList();

		Map<Long, List<CanchaDeporteResumenView>> deportesPorCancha = new HashMap<>();
		for (CanchaDeporte cd : canchaDeporteRepository.findActivosConDeporteByCanchaIdIn(canchaIds)) {
			deportesPorCancha
				.computeIfAbsent(cd.getCancha().getId(), ignored -> new ArrayList<>())
				.add(new CanchaDeporteResumenView(
					cd.getDeporte().getId(),
					cd.getDeporte().getNombre(),
					cd.getDuracionTurnoMinutos(),
					cd.getPrecioTurno()
				));
		}

		Map<Long, List<HorarioCancha>> horariosPorCancha = new HashMap<>();
		for (HorarioCancha horario : horarioCanchaRepository.findByCanchaIdIn(canchaIds)) {
			horariosPorCancha
				.computeIfAbsent(horario.getCancha().getId(), ignored -> new ArrayList<>())
				.add(horario);
		}

		List<CanchaResumenView> vistas = paginaEntidades.getContent().stream()
			.map(cancha -> new CanchaResumenView(
				cancha.getId(),
				cancha.getNombre(),
				cancha.getTipoSuperficie().getEtiqueta(),
				cancha.isTechada(),
				cancha.isIluminacion(),
				cancha.getObservaciones(),
				cancha.getImagenRuta(),
				cancha.isActivo(),
				List.copyOf(deportesPorCancha.getOrDefault(cancha.getId(), List.of())),
				construirResumenHorario(horariosPorCancha.getOrDefault(cancha.getId(), List.of()))
			))
			.toList();

		return new PageImpl<>(vistas, paginaEntidades.getPageable(), paginaEntidades.getTotalElements());
	}

	@Override
	@Transactional(readOnly = true)
	public List<DeporteOpcionView> listarDeportesFiltro() {
		return deporteRepository.findByActivoTrueOrderByNombreAsc().stream()
			.map(deporte -> new DeporteOpcionView(deporte.getId(), deporte.getNombre()))
			.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public CanchaForm obtenerFormularioNuevo() {
		CanchaForm form = new CanchaForm();
		form.setTipoSuperficie(TipoSuperficie.CESPED_SINTETICO);
		form.setModoHorario(ModoHorarioCancha.GENERAL);
		form.setHoraAperturaGeneral(APERTURA_DEFAULT);
		form.setHoraCierreGeneral(CIERRE_DEFAULT);
		form.setHorariosPorDia(crearHorariosPorDefecto(APERTURA_DEFAULT, CIERRE_DEFAULT));
		form.setDeportes(construirItemsDeporteParaNuevo());
		return form;
	}

	@Override
	@Transactional(readOnly = true)
	public CanchaForm obtenerFormularioEdicion(Long id) {
		Cancha cancha = canchaRepository.findById(id)
			.orElseThrow(() -> new ReglaNegocioException("La cancha solicitada no existe."));

		CanchaForm form = new CanchaForm();
		form.setId(cancha.getId());
		form.setNombre(cancha.getNombre());
		form.setTipoSuperficie(cancha.getTipoSuperficie());
		form.setTechada(cancha.isTechada());
		form.setIluminacion(cancha.isIluminacion());
		form.setObservaciones(cancha.getObservaciones());
		form.setImagenRuta(cancha.getImagenRuta());

		List<HorarioCancha> horariosPersistidos = horarioCanchaRepository.findByCanchaId(cancha.getId());
		cargarHorariosEnFormulario(form, horariosPersistidos);

		List<CanchaDeporte> asignaciones = canchaDeporteRepository.findAllConDeporteByCanchaId(cancha.getId());
		form.setDeportes(construirItemsDeporteParaEdicion(asignaciones));

		return form;
	}

	@Override
	@Transactional(readOnly = true)
	public void completarDatosFormulario(CanchaForm form) {
		if (form.getTipoSuperficie() == null) {
			form.setTipoSuperficie(TipoSuperficie.CESPED_SINTETICO);
		}
		if (form.getModoHorario() == null) {
			form.setModoHorario(ModoHorarioCancha.GENERAL);
		}
		if (form.getHoraAperturaGeneral() == null) {
			form.setHoraAperturaGeneral(APERTURA_DEFAULT);
		}
		if (form.getHoraCierreGeneral() == null) {
			form.setHoraCierreGeneral(CIERRE_DEFAULT);
		}

		Map<DayOfWeek, HorarioDiaFormItem> enviadosPorDia = new EnumMap<>(DayOfWeek.class);
		for (HorarioDiaFormItem item : form.getHorariosPorDia()) {
			if (item != null && item.getDiaSemana() != null) {
				enviadosPorDia.put(item.getDiaSemana(), item);
			}
		}
		List<HorarioDiaFormItem> horariosNormalizados = new ArrayList<>(7);
		for (DayOfWeek dia : DayOfWeek.values()) {
			HorarioDiaFormItem enviado = enviadosPorDia.get(dia);
			if (enviado != null) {
				enviado.setDiaEtiqueta(etiquetaDia(dia));
				horariosNormalizados.add(enviado);
			} else {
				horariosNormalizados.add(new HorarioDiaFormItem(
					dia,
					etiquetaDia(dia),
					false,
					form.getHoraAperturaGeneral(),
					form.getHoraCierreGeneral()
				));
			}
		}
		form.setHorariosPorDia(horariosNormalizados);

		Map<Long, CanchaDeporteFormItem> enviadosPorDeporte = new HashMap<>();
		for (CanchaDeporteFormItem item : form.getDeportes()) {
			if (item != null && item.getDeporteId() != null) {
				enviadosPorDeporte.put(item.getDeporteId(), item);
			}
		}

		Map<Long, Deporte> catalogoPorId = new LinkedHashMap<>();
		for (Deporte activo : deporteRepository.findByActivoTrueOrderByNombreAsc()) {
			catalogoPorId.put(activo.getId(), activo);
		}
		if (form.getId() != null) {
			for (CanchaDeporte cd : canchaDeporteRepository.findAllConDeporteByCanchaId(form.getId())) {
				if (cd.isActivo()) {
					catalogoPorId.putIfAbsent(cd.getDeporte().getId(), cd.getDeporte());
				}
			}
		}
		for (Long deporteId : enviadosPorDeporte.keySet()) {
			if (!catalogoPorId.containsKey(deporteId)) {
				deporteRepository.findById(deporteId).ifPresent(d -> catalogoPorId.put(d.getId(), d));
			}
		}

		List<CanchaDeporteFormItem> deportesNormalizados = catalogoPorId.values().stream()
			.sorted(Comparator.comparing(Deporte::getNombre, String.CASE_INSENSITIVE_ORDER))
			.map(deporte -> {
				CanchaDeporteFormItem enviado = enviadosPorDeporte.get(deporte.getId());
				if (enviado != null) {
					enviado.setDeporteNombre(deporte.getNombre());
					if (enviado.getDuracionTurnoMinutos() == null) {
						enviado.setDuracionTurnoMinutos(60);
					}
					return enviado;
				}
				return new CanchaDeporteFormItem(deporte.getId(), deporte.getNombre(), false, 60, null);
			})
			.toList();

		form.setDeportes(new ArrayList<>(deportesNormalizados));
	}

	@Override
	@Transactional
	public Long guardar(CanchaForm form) {
		String nombreNormalizado = form.getNombre().trim();
		if (nombreNormalizado.isEmpty()) {
			throw new ReglaNegocioException("El nombre de la cancha es obligatorio.");
		}
		TipoSuperficie tipoSuperficie = form.getTipoSuperficie();
		if (tipoSuperficie == null) {
			throw new ReglaNegocioException("Seleccioná el tipo de superficie de la cancha.");
		}
		ModoHorarioCancha modoHorario = form.getModoHorario();
		if (modoHorario == null) {
			throw new ReglaNegocioException("Seleccioná el modo de horario de la cancha.");
		}

		Long canchaId = form.getId();
		if (canchaId == null) {
			if (canchaRepository.existsByNombreIgnoreCase(nombreNormalizado)) {
				throw new ReglaNegocioException("Ya existe una cancha registrada con el nombre \"" + nombreNormalizado + "\".");
			}
		} else {
			if (canchaRepository.existsByNombreIgnoreCaseAndIdNot(nombreNormalizado, canchaId)) {
				throw new ReglaNegocioException("Ya existe otra cancha registrada con el nombre \"" + nombreNormalizado + "\".");
			}
		}

		Map<DayOfWeek, HorarioNormalizado> horariosObjetivo = validarYConstruirHorarios(form, modoHorario);

		Cancha cancha;
		if (canchaId == null) {
			cancha = new Cancha(
				nombreNormalizado,
				tipoSuperficie,
				form.isTechada(),
				form.isIluminacion(),
				normalizarTextoOpcional(form.getObservaciones()),
				normalizarTextoOpcional(form.getImagenRuta())
			);
		} else {
			cancha = canchaRepository.findById(canchaId)
				.orElseThrow(() -> new ReglaNegocioException("La cancha que intentás editar no existe."));
			cancha.setNombre(nombreNormalizado);
			cancha.setTipoSuperficie(tipoSuperficie);
			cancha.setTechada(form.isTechada());
			cancha.setIluminacion(form.isIluminacion());
			cancha.setObservaciones(normalizarTextoOpcional(form.getObservaciones()));
			cancha.setImagenRuta(normalizarTextoOpcional(form.getImagenRuta()));
		}

		aplicarDeportes(cancha, form.getDeportes());
		aplicarHorarios(cancha, horariosObjetivo);

		Cancha guardada = canchaRepository.save(cancha);
		return guardada.getId();
	}

	@Override
	@Transactional
	public void cambiarEstado(Long id, boolean activo) {
		Cancha cancha = canchaRepository.findById(id)
			.orElseThrow(() -> new ReglaNegocioException("La cancha seleccionada no existe."));
		cancha.setActivo(activo);
		canchaRepository.save(cancha);
	}

	private void aplicarDeportes(Cancha cancha, List<CanchaDeporteFormItem> itemsEnviados) {
		Map<Long, CanchaDeporte> existentesPorDeporteId = new HashMap<>();
		for (CanchaDeporte cd : cancha.getDeportes()) {
			existentesPorDeporteId.put(cd.getDeporte().getId(), cd);
		}

		Map<Long, CanchaDeporteFormItem> habilitadosPorDeporteId = new LinkedHashMap<>();
		for (CanchaDeporteFormItem item : itemsEnviados) {
			if (item == null || !item.isHabilitado() || item.getDeporteId() == null) {
				continue;
			}
			habilitadosPorDeporteId.put(item.getDeporteId(), item);
		}

		if (habilitadosPorDeporteId.isEmpty()) {
			throw new ReglaNegocioException("Debés habilitar al menos un deporte para la cancha.");
		}

		for (Map.Entry<Long, CanchaDeporteFormItem> entry : habilitadosPorDeporteId.entrySet()) {
			Long deporteId = entry.getKey();
			CanchaDeporteFormItem item = entry.getValue();

			Deporte deporte = deporteRepository.findById(deporteId)
				.orElseThrow(() -> new ReglaNegocioException("Uno de los deportes seleccionados no existe."));

			CanchaDeporte existente = existentesPorDeporteId.get(deporteId);
			if (!deporte.isActivo() && (existente == null || !existente.isActivo())) {
				throw new ReglaNegocioException("El deporte \"" + deporte.getNombre() + "\" está inactivo y no puede habilitarse.");
			}

			Integer duracion = item.getDuracionTurnoMinutos();
			if (duracion == null || duracion < DURACION_MINIMA_MINUTOS || duracion > DURACION_MAXIMA_MINUTOS) {
				throw new ReglaNegocioException(
					"La duración del turno para " + deporte.getNombre() + " debe estar entre 15 y 360 minutos."
				);
			}

			BigDecimal precio = item.getPrecioTurno();
			if (precio == null || precio.compareTo(BigDecimal.ZERO) < 0) {
				throw new ReglaNegocioException(
					"El precio del turno para " + deporte.getNombre() + " debe ser mayor o igual a 0."
				);
			}
			BigDecimal precioNormalizado = precio.setScale(2, RoundingMode.HALF_UP);

			if (existente != null) {
				existente.setDuracionTurnoMinutos(duracion);
				existente.setPrecioTurno(precioNormalizado);
				existente.setActivo(true);
			} else {
				cancha.getDeportes().add(new CanchaDeporte(cancha, deporte, duracion, precioNormalizado));
			}
		}

		for (Map.Entry<Long, CanchaDeporte> entry : existentesPorDeporteId.entrySet()) {
			if (!habilitadosPorDeporteId.containsKey(entry.getKey())) {
				entry.getValue().setActivo(false);
			}
		}
	}

	private Map<DayOfWeek, HorarioNormalizado> validarYConstruirHorarios(CanchaForm form, ModoHorarioCancha modoHorario) {
		Map<DayOfWeek, HorarioNormalizado> resultado = new EnumMap<>(DayOfWeek.class);

		if (modoHorario == ModoHorarioCancha.GENERAL) {
			LocalTime apertura = form.getHoraAperturaGeneral();
			LocalTime cierre = form.getHoraCierreGeneral();
			if (apertura == null || cierre == null) {
				throw new ReglaNegocioException("Ingresá la hora de apertura y cierre para el horario general.");
			}
			if (apertura.equals(cierre)) {
				throw new ReglaNegocioException("La hora de apertura y la hora de cierre no pueden ser iguales.");
			}
			for (DayOfWeek dia : DayOfWeek.values()) {
				resultado.put(dia, new HorarioNormalizado(false, apertura, cierre));
			}
			return resultado;
		}

		Map<DayOfWeek, HorarioDiaFormItem> enviadosPorDia = new EnumMap<>(DayOfWeek.class);
		for (HorarioDiaFormItem item : form.getHorariosPorDia()) {
			if (item != null && item.getDiaSemana() != null) {
				enviadosPorDia.put(item.getDiaSemana(), item);
			}
		}

		int diasAbiertos = 0;
		for (DayOfWeek dia : DayOfWeek.values()) {
			HorarioDiaFormItem item = enviadosPorDia.get(dia);
			if (item == null || item.isCerrado()) {
				resultado.put(dia, new HorarioNormalizado(true, null, null));
				continue;
			}
			LocalTime apertura = item.getHoraApertura();
			LocalTime cierre = item.getHoraCierre();
			if (apertura == null || cierre == null) {
				throw new ReglaNegocioException(
					"Ingresá la hora de apertura y cierre para " + etiquetaDia(dia) + " o marcalo como cerrado."
				);
			}
			if (apertura.equals(cierre)) {
				throw new ReglaNegocioException(
					"La hora de apertura y cierre de " + etiquetaDia(dia) + " no pueden ser iguales."
				);
			}
			diasAbiertos++;
			resultado.put(dia, new HorarioNormalizado(false, apertura, cierre));
		}

		if (diasAbiertos == 0) {
			throw new ReglaNegocioException("La cancha debe tener al menos un día abierto en la semana.");
		}

		return resultado;
	}

	private void aplicarHorarios(Cancha cancha, Map<DayOfWeek, HorarioNormalizado> horariosObjetivo) {
		Map<DayOfWeek, HorarioCancha> existentesPorDia = new EnumMap<>(DayOfWeek.class);
		for (HorarioCancha horario : cancha.getHorarios()) {
			existentesPorDia.put(horario.getDiaSemana(), horario);
		}

		for (DayOfWeek dia : DayOfWeek.values()) {
			HorarioNormalizado objetivo = horariosObjetivo.get(dia);
			if (objetivo == null) {
				continue;
			}
			HorarioCancha existente = existentesPorDia.get(dia);
			if (existente != null) {
				existente.setCerrado(objetivo.cerrado());
				existente.setHoraApertura(objetivo.horaApertura());
				existente.setHoraCierre(objetivo.horaCierre());
			} else {
				cancha.getHorarios().add(new HorarioCancha(
					cancha,
					dia,
					objetivo.cerrado(),
					objetivo.horaApertura(),
					objetivo.horaCierre()
				));
			}
		}
	}

	private void cargarHorariosEnFormulario(CanchaForm form, List<HorarioCancha> horariosPersistidos) {
		Map<DayOfWeek, HorarioCancha> porDia = new EnumMap<>(DayOfWeek.class);
		for (HorarioCancha horario : horariosPersistidos) {
			porDia.put(horario.getDiaSemana(), horario);
		}

		List<HorarioDiaFormItem> items = new ArrayList<>(7);
		boolean todosAbiertosMismoHorario = true;
		@Nullable LocalTime aperturaReferencia = null;
		@Nullable LocalTime cierreReferencia = null;
		@Nullable LocalTime primeraAperturaAbierta = null;
		@Nullable LocalTime primerCierreAbierto = null;

		for (DayOfWeek dia : DayOfWeek.values()) {
			HorarioCancha persistido = porDia.get(dia);
			if (persistido == null) {
				todosAbiertosMismoHorario = false;
				items.add(new HorarioDiaFormItem(dia, etiquetaDia(dia), true, null, null));
				continue;
			}

			items.add(new HorarioDiaFormItem(
				dia,
				etiquetaDia(dia),
				persistido.isCerrado(),
				persistido.getHoraApertura(),
				persistido.getHoraCierre()
			));

			if (persistido.isCerrado() || persistido.getHoraApertura() == null || persistido.getHoraCierre() == null) {
				todosAbiertosMismoHorario = false;
			} else {
				if (primeraAperturaAbierta == null) {
					primeraAperturaAbierta = persistido.getHoraApertura();
					primerCierreAbierto = persistido.getHoraCierre();
				}
				if (aperturaReferencia == null) {
					aperturaReferencia = persistido.getHoraApertura();
					cierreReferencia = persistido.getHoraCierre();
				} else if (!Objects.equals(aperturaReferencia, persistido.getHoraApertura())
					|| !Objects.equals(cierreReferencia, persistido.getHoraCierre())) {
					todosAbiertosMismoHorario = false;
				}
			}
		}

		form.setHorariosPorDia(items);
		if (todosAbiertosMismoHorario && aperturaReferencia != null && cierreReferencia != null) {
			form.setModoHorario(ModoHorarioCancha.GENERAL);
			form.setHoraAperturaGeneral(aperturaReferencia);
			form.setHoraCierreGeneral(cierreReferencia);
		} else {
			form.setModoHorario(ModoHorarioCancha.POR_DIA);
			form.setHoraAperturaGeneral(primeraAperturaAbierta != null ? primeraAperturaAbierta : APERTURA_DEFAULT);
			form.setHoraCierreGeneral(primerCierreAbierto != null ? primerCierreAbierto : CIERRE_DEFAULT);
		}
	}

	private List<HorarioDiaFormItem> crearHorariosPorDefecto(LocalTime apertura, LocalTime cierre) {
		List<HorarioDiaFormItem> items = new ArrayList<>(7);
		for (DayOfWeek dia : DayOfWeek.values()) {
			items.add(new HorarioDiaFormItem(dia, etiquetaDia(dia), false, apertura, cierre));
		}
		return items;
	}

	private List<CanchaDeporteFormItem> construirItemsDeporteParaNuevo() {
		return deporteRepository.findByActivoTrueOrderByNombreAsc().stream()
			.map(deporte -> new CanchaDeporteFormItem(deporte.getId(), deporte.getNombre(), false, 60, null))
			.toList();
	}

	private List<CanchaDeporteFormItem> construirItemsDeporteParaEdicion(List<CanchaDeporte> asignaciones) {
		Map<Long, CanchaDeporte> asignacionPorDeporteId = new HashMap<>();
		for (CanchaDeporte cd : asignaciones) {
			asignacionPorDeporteId.put(cd.getDeporte().getId(), cd);
		}

		Map<Long, Deporte> deportesVisibles = new LinkedHashMap<>();
		for (Deporte activo : deporteRepository.findByActivoTrueOrderByNombreAsc()) {
			deportesVisibles.put(activo.getId(), activo);
		}
		for (CanchaDeporte cd : asignaciones) {
			if (cd.isActivo()) {
				deportesVisibles.putIfAbsent(cd.getDeporte().getId(), cd.getDeporte());
			}
		}

		return deportesVisibles.values().stream()
			.sorted(Comparator.comparing(Deporte::getNombre, String.CASE_INSENSITIVE_ORDER))
			.map(deporte -> {
				CanchaDeporte asignacion = asignacionPorDeporteId.get(deporte.getId());
				if (asignacion != null && asignacion.isActivo()) {
					return new CanchaDeporteFormItem(
						deporte.getId(),
						deporte.getNombre(),
						true,
						asignacion.getDuracionTurnoMinutos(),
						asignacion.getPrecioTurno()
					);
				}
				return new CanchaDeporteFormItem(deporte.getId(), deporte.getNombre(), false, 60, null);
			})
			.toList();
	}

	private String construirResumenHorario(List<HorarioCancha> horarios) {
		if (horarios.isEmpty()) {
			return "Sin horarios configurados";
		}

		Map<DayOfWeek, HorarioCancha> porDia = new EnumMap<>(DayOfWeek.class);
		for (HorarioCancha horario : horarios) {
			porDia.put(horario.getDiaSemana(), horario);
		}

		List<DayOfWeek> diasCerrados = new ArrayList<>();
		List<GrupoHorario> gruposAbiertos = new ArrayList<>();

		for (DayOfWeek dia : DayOfWeek.values()) {
			HorarioCancha horario = porDia.get(dia);
			if (horario == null || horario.isCerrado()) {
				diasCerrados.add(dia);
				continue;
			}
			LocalTime apertura = horario.getHoraApertura();
			LocalTime cierre = horario.getHoraCierre();
			if (apertura == null || cierre == null) {
				diasCerrados.add(dia);
				continue;
			}
			String rango = formatearRango(apertura, cierre);
			if (!gruposAbiertos.isEmpty()) {
				GrupoHorario ultimo = gruposAbiertos.get(gruposAbiertos.size() - 1);
				if (ultimo.rango().equals(rango) && ultimo.fin().getValue() + 1 == dia.getValue()) {
					gruposAbiertos.set(gruposAbiertos.size() - 1, new GrupoHorario(ultimo.inicio(), dia, rango));
					continue;
				}
			}
			gruposAbiertos.add(new GrupoHorario(dia, dia, rango));
		}

		if (gruposAbiertos.isEmpty()) {
			return "Cerrada toda la semana";
		}

		if (diasCerrados.isEmpty() && gruposAbiertos.size() == 1) {
			GrupoHorario unico = gruposAbiertos.get(0);
			if (unico.inicio() == DayOfWeek.MONDAY && unico.fin() == DayOfWeek.SUNDAY) {
				return "Todos los días: " + unico.rango();
			}
		}

		List<String> partes = new ArrayList<>();
		for (GrupoHorario grupo : gruposAbiertos) {
			String diasTexto = grupo.inicio() == grupo.fin()
				? etiquetaDiaCorta(grupo.inicio())
				: etiquetaDiaCorta(grupo.inicio()) + "–" + etiquetaDiaCorta(grupo.fin());
			partes.add(diasTexto + " " + grupo.rango());
		}

		if (!diasCerrados.isEmpty()) {
			String cerradosTexto = String.join(", ", diasCerrados.stream().map(this::etiquetaDiaCorta).toList());
			partes.add("Cerrado: " + cerradosTexto);
		}

		return String.join(" · ", partes);
	}

	private String formatearRango(LocalTime apertura, LocalTime cierre) {
		String base = apertura.format(HORA_FORMATTER) + " a " + cierre.format(HORA_FORMATTER);
		return cierre.isBefore(apertura) ? base + " (+1d)" : base;
	}

	private String etiquetaDia(DayOfWeek dia) {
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

	private String etiquetaDiaCorta(DayOfWeek dia) {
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

	@Nullable
	private String normalizarTextoOpcional(@Nullable String valor) {
		if (valor == null) {
			return null;
		}
		String limpio = valor.trim();
		return limpio.isEmpty() ? null : limpio;
	}

	private record HorarioNormalizado(
		boolean cerrado,
		@Nullable LocalTime horaApertura,
		@Nullable LocalTime horaCierre
	) {
	}

	private record GrupoHorario(
		DayOfWeek inicio,
		DayOfWeek fin,
		String rango
	) {
	}

}
