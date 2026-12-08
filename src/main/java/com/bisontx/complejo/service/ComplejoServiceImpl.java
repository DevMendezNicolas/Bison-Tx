package com.bisontx.complejo.service;

import com.bisontx.common.service.AlmacenamientoImagenService;
import com.bisontx.common.service.CategoriaImagen;
import com.bisontx.complejo.model.dto.AliasPagoForm;
import com.bisontx.complejo.model.dto.AliasPagoView;
import com.bisontx.complejo.model.dto.ComplejoMarcaView;
import com.bisontx.complejo.model.dto.ConfiguracionComplejoForm;
import com.bisontx.complejo.model.entity.AliasPago;
import com.bisontx.complejo.model.entity.ConfiguracionComplejo;
import com.bisontx.complejo.repository.AliasPagoRepository;
import com.bisontx.complejo.repository.ConfiguracionComplejoRepository;
import com.bisontx.exception.ReglaNegocioException;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ComplejoServiceImpl implements ComplejoService {

	private final ConfiguracionComplejoRepository complejoRepository;
	private final AliasPagoRepository aliasPagoRepository;
	private final AlmacenamientoImagenService almacenamientoImagenService;

	public ComplejoServiceImpl(
		ConfiguracionComplejoRepository complejoRepository,
		AliasPagoRepository aliasPagoRepository,
		AlmacenamientoImagenService almacenamientoImagenService
	) {
		this.complejoRepository = complejoRepository;
		this.aliasPagoRepository = aliasPagoRepository;
		this.almacenamientoImagenService = almacenamientoImagenService;
	}

	@Override
	@Transactional(readOnly = true)
	public ComplejoMarcaView obtenerMarcaPublica() {
		return complejoRepository.findFirstByOrderByIdAsc()
			.map(c -> new ComplejoMarcaView(c.getNombre(), c.getLogoRuta()))
			.orElse(new ComplejoMarcaView("Bison-tx", null));
	}

	@Override
	@Transactional(readOnly = true)
	public ConfiguracionComplejoForm obtenerFormularioConfiguracion() {
		ConfiguracionComplejo complejo = obtenerComplejoSingleton();
		return new ConfiguracionComplejoForm(
			complejo.getNombre(),
			complejo.getRazonSocial(),
			complejo.getCuit(),
			complejo.getDireccion(),
			complejo.getTelefono(),
			complejo.getEmailContacto(),
			complejo.getLogoRuta(),
			false,
			complejo.getPorcentajeSenaSugerido(),
			complejo.getToleranciaNoShowMinutos(),
			complejo.getHorasAnticipacionCancelacion(),
			complejo.getPoliticasCancelacion()
		);
	}

	@Override
	@Transactional
	public void actualizarConfiguracion(ConfiguracionComplejoForm form, @Nullable MultipartFile archivoLogo) {
		ConfiguracionComplejo complejo = obtenerComplejoSingleton();
		boolean hayArchivoNuevo = archivoLogo != null && !archivoLogo.isEmpty();
		if (hayArchivoNuevo) {
			almacenamientoImagenService.validarImagen(archivoLogo);
		}

		String logoAnterior = complejo.getLogoRuta();
		String logoNuevo = logoAnterior;
		String rutaRecienGuardada = null;

		try {
			if (hayArchivoNuevo && archivoLogo != null) {
				rutaRecienGuardada = almacenamientoImagenService.guardarImagen(archivoLogo, CategoriaImagen.COMPLEJO);
				logoNuevo = rutaRecienGuardada;
			} else if (form.quitarLogoActivo()) {
				logoNuevo = null;
			}

			complejo.setNombre(form.nombre().trim());
			complejo.setRazonSocial(normalizarTextoOpcional(form.razonSocial()));
			complejo.setCuit(normalizarTextoOpcional(form.cuit()));
			complejo.setDireccion(form.direccion().trim());
			complejo.setTelefono(form.telefono().trim());
			complejo.setEmailContacto(normalizarEmailOpcional(form.emailContacto()));
			complejo.setLogoRuta(logoNuevo);
			complejo.setPorcentajeSenaSugerido(form.porcentajeSenaSugerido());
			complejo.setToleranciaNoShowMinutos(form.toleranciaNoShowMinutos());
			complejo.setHorasAnticipacionCancelacion(form.horasAnticipacionCancelacion());
			complejo.setPoliticasCancelacion(normalizarTextoOpcional(form.politicasCancelacion()));
			complejoRepository.save(complejo);
		} catch (RuntimeException ex) {
			almacenamientoImagenService.eliminarSiEsLocal(rutaRecienGuardada);
			throw ex;
		}

		if (logoAnterior != null && !logoAnterior.equals(logoNuevo)) {
			almacenamientoImagenService.eliminarSiEsLocal(logoAnterior);
		}
	}

	@Override
	@Transactional(readOnly = true)
	public List<AliasPagoView> listarAlias() {
		return aliasPagoRepository.findAllByOrderByActivoDescEsPrincipalDescAliasAsc().stream()
			.map(alias -> new AliasPagoView(
				alias.getId(),
				alias.getAlias(),
				alias.getCbuCvu(),
				alias.getTitular(),
				alias.getBancoBilletera(),
				alias.isEsPrincipal(),
				alias.isActivo()
			))
			.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public AliasPagoForm obtenerFormularioAlias(Long aliasId) {
		AliasPago alias = aliasPagoRepository.findById(aliasId)
			.orElseThrow(() -> new ReglaNegocioException("El alias de cobro solicitado no existe."));
		return new AliasPagoForm(
			alias.getId(),
			alias.getAlias(),
			alias.getCbuCvu(),
			alias.getTitular(),
			alias.getBancoBilletera(),
			alias.isEsPrincipal()
		);
	}

	@Override
	@Transactional
	public void guardarAlias(AliasPagoForm form) {
		String aliasNormalizado = form.alias().trim();
		String cbuNormalizado = normalizarTextoOpcional(form.cbuCvu());

		if (form.id() == null) {
			validarDuplicadosAliasNuevo(aliasNormalizado, cbuNormalizado);
			ConfiguracionComplejo complejo = obtenerComplejoSingleton();
			if (form.esPrincipal()) {
				quitarPrincipalActual(null);
			}
			AliasPago nuevo = new AliasPago(
				complejo,
				aliasNormalizado,
				cbuNormalizado,
				form.titular().trim(),
				form.bancoBilletera().trim(),
				form.esPrincipal()
			);
			aliasPagoRepository.save(nuevo);
			return;
		}

		AliasPago existente = aliasPagoRepository.findById(form.id())
			.orElseThrow(() -> new ReglaNegocioException("El alias de cobro a editar no existe."));
		validarDuplicadosAliasEdicion(existente.getId(), aliasNormalizado, cbuNormalizado);

		if (form.esPrincipal()) {
			if (!existente.isActivo()) {
				throw new ReglaNegocioException("No se puede marcar como principal un alias inactivo.");
			}
			quitarPrincipalActual(existente.getId());
		}

		existente.setAlias(aliasNormalizado);
		existente.setCbuCvu(cbuNormalizado);
		existente.setTitular(form.titular().trim());
		existente.setBancoBilletera(form.bancoBilletera().trim());
		existente.setEsPrincipal(form.esPrincipal());
		aliasPagoRepository.save(existente);
	}

	@Override
	@Transactional
	public void marcarComoPrincipal(Long aliasId) {
		AliasPago alias = aliasPagoRepository.findById(aliasId)
			.orElseThrow(() -> new ReglaNegocioException("El alias seleccionado no existe."));
		if (!alias.isActivo()) {
			throw new ReglaNegocioException("Reactivá el alias antes de marcarlo como principal.");
		}
		quitarPrincipalActual(alias.getId());
		alias.setEsPrincipal(true);
		aliasPagoRepository.save(alias);
	}

	@Override
	@Transactional
	public void cambiarEstadoAlias(Long aliasId, boolean activo) {
		AliasPago alias = aliasPagoRepository.findById(aliasId)
			.orElseThrow(() -> new ReglaNegocioException("El alias seleccionado no existe."));
		alias.setActivo(activo);
		if (!activo && alias.isEsPrincipal()) {
			alias.setEsPrincipal(false);
		}
		aliasPagoRepository.save(alias);
	}

	private ConfiguracionComplejo obtenerComplejoSingleton() {
		return complejoRepository.findFirstByOrderByIdAsc()
			.orElseThrow(() -> new ReglaNegocioException("No se encontró la configuración inicial del complejo."));
	}

	private void validarDuplicadosAliasNuevo(String alias, @Nullable String cbuCvu) {
		if (aliasPagoRepository.existsByAliasIgnoreCase(alias)) {
			throw new ReglaNegocioException("Ya existe otro alias registrado con el mismo nombre.");
		}
		if (cbuCvu != null && aliasPagoRepository.existsByCbuCvu(cbuCvu)) {
			throw new ReglaNegocioException("Ya existe otro alias registrado con ese CBU/CVU.");
		}
	}

	private void validarDuplicadosAliasEdicion(Long id, String alias, @Nullable String cbuCvu) {
		if (aliasPagoRepository.existsByAliasIgnoreCaseAndIdNot(alias, id)) {
			throw new ReglaNegocioException("Ya existe otro alias registrado con el mismo nombre.");
		}
		if (cbuCvu != null && aliasPagoRepository.existsByCbuCvuAndIdNot(cbuCvu, id)) {
			throw new ReglaNegocioException("Ya existe otro alias registrado con ese CBU/CVU.");
		}
	}

	private void quitarPrincipalActual(@Nullable Long idAExcluir) {
		List<AliasPago> todos = aliasPagoRepository.findAll();
		for (AliasPago item : todos) {
			if (item.isEsPrincipal() && (idAExcluir == null || !item.getId().equals(idAExcluir))) {
				item.setEsPrincipal(false);
				aliasPagoRepository.save(item);
			}
		}
	}

	@Nullable
	private String normalizarTextoOpcional(@Nullable String valor) {
		if (valor == null) {
			return null;
		}
		String limpio = valor.trim();
		return limpio.isEmpty() ? null : limpio;
	}

	@Nullable
	private String normalizarEmailOpcional(@Nullable String valor) {
		String limpio = normalizarTextoOpcional(valor);
		return limpio == null ? null : limpio.toLowerCase();
	}

}
