package com.bisontx.deporte.service;

import com.bisontx.common.service.AlmacenamientoImagenService;
import com.bisontx.common.service.CategoriaImagen;
import com.bisontx.deporte.model.dto.DeporteForm;
import com.bisontx.deporte.model.dto.DeporteSugeridoView;
import com.bisontx.deporte.model.dto.DeporteView;
import com.bisontx.deporte.model.entity.Deporte;
import com.bisontx.deporte.repository.DeporteRepository;
import com.bisontx.exception.ReglaNegocioException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DeporteServiceImpl implements DeporteService {

	private static final int MAX_TAMANIO_PAGINA = 50;

	private static final List<DeporteSugeridoView> CATALOGO_SUGERIDOS = List.of(
		new DeporteSugeridoView("FUTBOL_5", "Fútbol 5", "Fútbol reducido para 5 jugadores por equipo.", null),
		new DeporteSugeridoView("FUTBOL_7", "Fútbol 7", "Fútbol para 7 jugadores por equipo en cancha mediana.", null),
		new DeporteSugeridoView("FUTBOL_11", "Fútbol 11", "Fútbol reglamentario de 11 jugadores por equipo.", null),
		new DeporteSugeridoView("PADEL", "Pádel", "Deporte de paleta en parejas en cancha cerrada.", null),
		new DeporteSugeridoView("TENIS", "Tenis", "Singles o dobles en superficie rápida o polvo de ladrillo.", null),
		new DeporteSugeridoView("BASQUET", "Básquet", "Básquetbol 5 vs 5 o media cancha 3 vs 3.", null),
		new DeporteSugeridoView("VOLEY", "Vóley", "Vóleibol indoor o beach vóley por equipos.", null),
		new DeporteSugeridoView("HOCKEY", "Hockey", "Hockey sobre césped sintético o pista.", null),
		new DeporteSugeridoView("NATACION", "Natación", "Carriles de pileta climatizada o al aire libre.", null)
	);

	private static final Map<String, DeporteSugeridoView> CATALOGO_POR_CODIGO = crearIndiceCatalogo();

	private final DeporteRepository deporteRepository;
	private final AuditorAware<String> auditorAware;
	private final AlmacenamientoImagenService almacenamientoImagenService;

	public DeporteServiceImpl(
		DeporteRepository deporteRepository,
		AuditorAware<String> auditorAware,
		AlmacenamientoImagenService almacenamientoImagenService
	) {
		this.deporteRepository = deporteRepository;
		this.auditorAware = auditorAware;
		this.almacenamientoImagenService = almacenamientoImagenService;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<DeporteView> listarPaginado(@Nullable String texto, @Nullable Boolean soloActivos, Pageable pageable) {
		String textoNormalizado = normalizarTextoOpcional(texto);
		int pagina = Math.max(pageable.getPageNumber(), 0);
		int tamanio = Math.min(Math.max(pageable.getPageSize(), 1), MAX_TAMANIO_PAGINA);
		Page<Deporte> paginaEntidades = deporteRepository.buscarPaginado(
			textoNormalizado,
			soloActivos,
			PageRequest.of(pagina, tamanio)
		);

		List<Long> ids = paginaEntidades.getContent().stream()
			.map(Deporte::getId)
			.toList();
		Map<Long, Long> canchasPorDeporte = obtenerConteoCanchasActivas(ids);

		return paginaEntidades.map(deporte -> new DeporteView(
			deporte.getId(),
			deporte.getNombre(),
			deporte.getDescripcion(),
			deporte.getImagenRuta(),
			deporte.isActivo(),
			canchasPorDeporte.getOrDefault(deporte.getId(), 0L)
		));
	}

	@Override
	@Transactional(readOnly = true)
	public List<DeporteSugeridoView> listarSugeridosDisponibles() {
		Set<String> existentes = obtenerClavesExistentes();
		return CATALOGO_SUGERIDOS.stream()
			.filter(sugerido -> !existentes.contains(normalizarClave(sugerido.nombre())))
			.toList();
	}

	@Override
	@Transactional
	public int agregarSugeridos(List<String> codigos) {
		List<String> codigosLimpios = codigos.stream()
			.filter(codigo -> codigo != null && !codigo.isBlank())
			.map(codigo -> codigo.trim().toUpperCase(Locale.ROOT))
			.distinct()
			.toList();

		if (codigosLimpios.isEmpty()) {
			throw new ReglaNegocioException("Seleccioná al menos un deporte sugerido para agregar.");
		}

		List<DeporteSugeridoView> seleccionados = new ArrayList<>();
		for (String codigo : codigosLimpios) {
			DeporteSugeridoView item = CATALOGO_POR_CODIGO.get(codigo);
			if (item != null) {
				seleccionados.add(item);
			}
		}

		if (seleccionados.isEmpty()) {
			throw new ReglaNegocioException("Los códigos de deportes seleccionados no son válidos.");
		}

		Set<String> existentes = obtenerClavesExistentes();
		List<Deporte> nuevos = new ArrayList<>();
		for (DeporteSugeridoView sugerido : seleccionados) {
			String clave = normalizarClave(sugerido.nombre());
			if (!existentes.contains(clave) && !deporteRepository.existsByNombreIgnoreCase(sugerido.nombre())) {
				nuevos.add(new Deporte(sugerido.nombre(), sugerido.descripcion(), sugerido.imagenRuta()));
				existentes.add(clave);
			}
		}

		if (!nuevos.isEmpty()) {
			deporteRepository.saveAll(nuevos);
		}
		return nuevos.size();
	}

	@Override
	@Transactional(readOnly = true)
	public DeporteForm obtenerFormulario(Long id) {
		Deporte deporte = deporteRepository.findById(id)
			.orElseThrow(() -> new ReglaNegocioException("El deporte solicitado no existe."));
		return new DeporteForm(
			deporte.getId(),
			deporte.getNombre(),
			deporte.getDescripcion(),
			deporte.getImagenRuta(),
			false
		);
	}

	@Override
	@Transactional
	public void guardar(DeporteForm form, @Nullable MultipartFile archivoImagen) {
		String nombreNormalizado = form.nombre().trim();
		String descripcionNormalizada = normalizarTextoOpcional(form.descripcion());

		boolean hayArchivoNuevo = archivoImagen != null && !archivoImagen.isEmpty();
		if (hayArchivoNuevo) {
			almacenamientoImagenService.validarImagen(archivoImagen);
		}

		if (form.id() == null) {
			if (deporteRepository.existsByNombreIgnoreCase(nombreNormalizado)) {
				throw new ReglaNegocioException("Ya existe un deporte registrado con ese nombre.");
			}
			String imagenRuta = null;
			try {
				if (hayArchivoNuevo && archivoImagen != null) {
					imagenRuta = almacenamientoImagenService.guardarImagen(archivoImagen, CategoriaImagen.DEPORTES);
				}
				Deporte nuevo = new Deporte(nombreNormalizado, descripcionNormalizada, imagenRuta);
				deporteRepository.save(nuevo);
			} catch (RuntimeException ex) {
				almacenamientoImagenService.eliminarSiEsLocal(imagenRuta);
				throw ex;
			}
			return;
		}

		Deporte existente = deporteRepository.findById(form.id())
			.orElseThrow(() -> new ReglaNegocioException("El deporte a editar no existe."));
		if (deporteRepository.existsByNombreIgnoreCaseAndIdNot(nombreNormalizado, existente.getId())) {
			throw new ReglaNegocioException("Ya existe otro deporte registrado con ese nombre.");
		}

		String imagenAnterior = existente.getImagenRuta();
		String imagenNueva = imagenAnterior;
		String rutaRecienGuardada = null;
		try {
			if (hayArchivoNuevo && archivoImagen != null) {
				rutaRecienGuardada = almacenamientoImagenService.guardarImagen(archivoImagen, CategoriaImagen.DEPORTES);
				imagenNueva = rutaRecienGuardada;
			} else if (form.quitarImagenActiva()) {
				imagenNueva = null;
			}

			existente.setNombre(nombreNormalizado);
			existente.setDescripcion(descripcionNormalizada);
			existente.setImagenRuta(imagenNueva);
			deporteRepository.save(existente);
		} catch (RuntimeException ex) {
			almacenamientoImagenService.eliminarSiEsLocal(rutaRecienGuardada);
			throw ex;
		}

		if (imagenAnterior != null && !imagenAnterior.equals(imagenNueva)) {
			almacenamientoImagenService.eliminarSiEsLocal(imagenAnterior);
		}
	}

	@Override
	@Transactional
	public int cambiarEstado(Long id, boolean activo) {
		Deporte deporte = deporteRepository.findById(id)
			.orElseThrow(() -> new ReglaNegocioException("El deporte seleccionado no existe."));
		deporte.setActivo(activo);
		deporteRepository.save(deporte);

		if (!activo) {
			String auditor = auditorAware.getCurrentAuditor().orElse("SISTEMA");
			return deporteRepository.desactivarAsignacionesEnCanchas(id, auditor);
		}
		return 0;
	}

	private Map<Long, Long> obtenerConteoCanchasActivas(List<Long> deporteIds) {
		if (deporteIds.isEmpty()) {
			return Map.of();
		}
		Map<Long, Long> conteo = new HashMap<>();
		for (Object[] fila : deporteRepository.contarCanchasActivasPorDeporte(deporteIds)) {
			if (fila.length >= 2 && fila[0] instanceof Number idNum && fila[1] instanceof Number cantNum) {
				conteo.put(idNum.longValue(), cantNum.longValue());
			}
		}
		return conteo;
	}

	private Set<String> obtenerClavesExistentes() {
		Set<String> claves = new HashSet<>();
		for (Deporte deporte : deporteRepository.findAllByOrderByNombreAsc()) {
			claves.add(normalizarClave(deporte.getNombre()));
		}
		return claves;
	}

	private static Map<String, DeporteSugeridoView> crearIndiceCatalogo() {
		Map<String, DeporteSugeridoView> indice = new LinkedHashMap<>();
		for (DeporteSugeridoView item : CATALOGO_SUGERIDOS) {
			indice.put(item.codigo(), item);
		}
		return Map.copyOf(indice);
	}

	private static String normalizarClave(String valor) {
		String sinAcentos = Normalizer.normalize(valor.trim(), Normalizer.Form.NFD)
			.replaceAll("\\p{M}", "");
		return sinAcentos.replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
	}

	@Nullable
	private String normalizarTextoOpcional(@Nullable String valor) {
		if (valor == null) {
			return null;
		}
		String limpio = valor.trim();
		return limpio.isEmpty() ? null : limpio;
	}

}
