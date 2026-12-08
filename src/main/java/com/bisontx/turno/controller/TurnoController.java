package com.bisontx.turno.controller;

import com.bisontx.complejo.model.dto.AliasPagoView;
import com.bisontx.complejo.service.ComplejoService;
import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.pago.model.entity.MedioPago;
import com.bisontx.security.CustomUserDetails;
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
import com.bisontx.turno.service.TurnoService;
import com.bisontx.usuario.model.entity.RolUsuario;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/turnos")
public class TurnoController {

	private final TurnoService turnoService;
	private final ComplejoService complejoService;

	public TurnoController(TurnoService turnoService, ComplejoService complejoService) {
		this.turnoService = turnoService;
		this.complejoService = complejoService;
	}

	@GetMapping
	public String agenda(
		@RequestParam(name = "canchaId", required = false) @Nullable Long canchaId,
		@RequestParam(name = "fechaInicio", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicio,
		@RequestHeader(name = "HX-Request", required = false) @Nullable String hxRequest,
		@AuthenticationPrincipal CustomUserDetails usuario,
		Model model
	) {
		AgendaTurnosView agenda = turnoService.obtenerAgenda(canchaId, fechaInicio, usuario.getRol());
		model.addAttribute("rutaActiva", "turnos");
		model.addAttribute("agenda", agenda);

		if ("true".equalsIgnoreCase(hxRequest)) {
			return "turno/fragments/agenda :: contenidoAgenda";
		}
		return "turno/index";
	}

	@GetMapping("/nuevo")
	public String cargarDrawerNuevo(
		@RequestParam(name = "canchaId") Long canchaId,
		@RequestParam(name = "fecha", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fecha,
		@RequestParam(name = "hora", required = false)
		@DateTimeFormat(pattern = "HH:mm") @Nullable LocalTime hora,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		Model model
	) {
		LocalDate fechaTurno = fecha != null ? fecha : LocalDate.now();
		CanchaSelectorView canchaActual = turnoService.obtenerResumenCancha(canchaId);
		List<DeporteCanchaOpcionView> deportes = turnoService.listarDeportesHabilitadosCancha(canchaId);
		List<AliasPagoView> aliasActivos = listarAliasActivos();
		Long deporteDefault = deportes.isEmpty() ? null : deportes.getFirst().deporteId();
		Long aliasPrincipal = aliasActivos.stream()
			.filter(AliasPagoView::esPrincipal)
			.map(AliasPagoView::id)
			.findFirst()
			.orElse(aliasActivos.isEmpty() ? null : aliasActivos.getFirst().id());

		TurnoReservaForm form = TurnoReservaForm.inicial(canchaId, fechaTurno, hora, deporteDefault, aliasPrincipal);
		PreviewDisponibilidadView preview = turnoService.previsualizarDisponibilidad(
			canchaId,
			fechaTurno,
			hora,
			deporteDefault,
			1,
			false,
			false,
			4,
			null,
			usuario.getRol()
		);

		cargarAtributosDrawerNuevo(model, canchaActual, form, deportes, aliasActivos, preview, fechaInicioAgenda);
		return "turno/fragments/turno-drawer-nuevo :: drawerNuevoTurno";
	}

	@GetMapping("/preview-disponibilidad")
	public String previewDisponibilidad(
		@RequestParam(name = "canchaId") Long canchaId,
		@RequestParam(name = "fechaOperativa", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaOperativa,
		@RequestParam(name = "horaInicio", required = false)
		@DateTimeFormat(pattern = "HH:mm") @Nullable LocalTime horaInicio,
		@RequestParam(name = "deporteId", required = false) @Nullable Long deporteId,
		@RequestParam(name = "bloquesConsecutivos", defaultValue = "1") int bloquesConsecutivos,
		@RequestParam(name = "conIluminacion", defaultValue = "false") boolean conIluminacion,
		@RequestParam(name = "esSemanal", defaultValue = "false") boolean esSemanal,
		@RequestParam(name = "cantidadSemanas", required = false) @Nullable Integer cantidadSemanas,
		@RequestParam(name = "excluirTurnoId", required = false) @Nullable Long excluirTurnoId,
		@AuthenticationPrincipal CustomUserDetails usuario,
		Model model
	) {
		PreviewDisponibilidadView preview = turnoService.previsualizarDisponibilidad(
			canchaId,
			fechaOperativa,
			horaInicio,
			deporteId,
			bloquesConsecutivos,
			conIluminacion,
			esSemanal,
			cantidadSemanas,
			excluirTurnoId,
			usuario.getRol()
		);
		model.addAttribute("preview", preview);
		return "turno/fragments/preview-disponibilidad :: previewDisponibilidad";
	}

	@PostMapping("/reservar")
	public String reservar(
		@Valid @ModelAttribute("reservaForm") TurnoReservaForm form,
		BindingResult bindingResult,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		RedirectAttributes redirectAttributes
	) {
		if (bindingResult.hasErrors()) {
			String primerError = bindingResult.getAllErrors().isEmpty()
				? "Revisá los datos de la reserva."
				: bindingResult.getAllErrors().getFirst().getDefaultMessage();
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", primerError);
			return construirRedirectAgenda(form.canchaId(), fechaInicioAgenda);
		}

		try {
			int creados = turnoService.reservar(form, usuario.getId(), usuario.getRol());
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				creados > 1
					? "Serie semanal agendada correctamente (" + creados + " turnos creados)."
					: "Turno agendado correctamente."
			);
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return construirRedirectAgenda(form.canchaId(), fechaInicioAgenda);
	}

	@GetMapping("/{id}/detalle")
	public String cargarDrawerDetalle(
		@PathVariable("id") Long id,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		Model model
	) {
		TurnoDetalleView detalle = turnoService.obtenerDetalle(id, usuario.getRol());
		List<AliasPagoView> aliasActivos = listarAliasActivos();
		Long aliasPrincipal = aliasActivos.stream()
			.filter(AliasPagoView::esPrincipal)
			.map(AliasPagoView::id)
			.findFirst()
			.orElse(aliasActivos.isEmpty() ? null : aliasActivos.getFirst().id());

		boolean puedeCancelarConPago = usuario.getRol() == RolUsuario.SUPER_ADMIN
			|| usuario.getRol() == RolUsuario.ENCARGADO;

		model.addAttribute("detalle", detalle);
		model.addAttribute("aliasActivos", aliasActivos);
		model.addAttribute("aliasPrincipalId", aliasPrincipal);
		model.addAttribute("mediosPago", MedioPago.values());
		model.addAttribute("puedeCancelarConPago", puedeCancelarConPago);
		model.addAttribute("fechaInicioAgenda", fechaInicioAgenda != null ? fechaInicioAgenda : LocalDate.now());
		return "turno/fragments/turno-drawer-detalle :: drawerDetalleTurno";
	}

	@PostMapping("/{id}/pagos")
	public String registrarCobroSaldo(
		@PathVariable("id") Long id,
		@Valid @ModelAttribute TurnoCobroSaldoForm form,
		BindingResult bindingResult,
		@RequestParam(name = "canchaId") Long canchaId,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		RedirectAttributes redirectAttributes
	) {
		if (bindingResult.hasErrors()) {
			String primerError = bindingResult.getAllErrors().isEmpty()
				? "Revisá el monto y medio de pago."
				: bindingResult.getAllErrors().getFirst().getDefaultMessage();
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", primerError);
			return construirRedirectAgenda(canchaId, fechaInicioAgenda);
		}

		try {
			turnoService.registrarCobroSaldo(id, form, usuario.getId());
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute("bannerMensaje", "Cobro registrado y saldo del turno actualizado.");
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return construirRedirectAgenda(canchaId, fechaInicioAgenda);
	}

	@PostMapping("/{id}/reprogramar")
	public String reprogramar(
		@PathVariable("id") Long id,
		@Valid @ModelAttribute TurnoReprogramarForm form,
		BindingResult bindingResult,
		@RequestParam(name = "canchaId") Long canchaId,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		RedirectAttributes redirectAttributes
	) {
		if (bindingResult.hasErrors()) {
			String primerError = bindingResult.getAllErrors().isEmpty()
				? "Revisá los datos para modificar el turno."
				: bindingResult.getAllErrors().getFirst().getDefaultMessage();
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", primerError);
			return construirRedirectAgenda(canchaId, fechaInicioAgenda);
		}

		try {
			int actualizados = turnoService.reprogramar(id, form, usuario.getRol());
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				actualizados > 1
					? "Se actualizaron " + actualizados + " turnos de la serie semanal."
					: "Turno modificado correctamente."
			);
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return construirRedirectAgenda(canchaId, fechaInicioAgenda);
	}

	@PostMapping("/{id}/extender-serie")
	public String extenderSerie(
		@PathVariable("id") Long id,
		@Valid @ModelAttribute TurnoExtenderSerieForm form,
		BindingResult bindingResult,
		@RequestParam(name = "canchaId") Long canchaId,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		RedirectAttributes redirectAttributes
	) {
		if (bindingResult.hasErrors()) {
			String primerError = bindingResult.getAllErrors().isEmpty()
				? "Indicá una cantidad válida de semanas."
				: bindingResult.getAllErrors().getFirst().getDefaultMessage();
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", primerError);
			return construirRedirectAgenda(canchaId, fechaInicioAgenda);
		}

		try {
			int agregadas = turnoService.extenderSerie(id, form, usuario.getRol());
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				agregadas == 1
					? "Serie semanal extendida por 1 semana adicional."
					: "Serie semanal extendida por " + agregadas + " semanas adicionales."
			);
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return construirRedirectAgenda(canchaId, fechaInicioAgenda);
	}

	@PostMapping("/{id}/cancelar")
	public String cancelar(
		@PathVariable("id") Long id,
		@ModelAttribute TurnoCancelarForm form,
		@RequestParam(name = "canchaId") Long canchaId,
		@RequestParam(name = "fechaInicioAgenda", required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) @Nullable LocalDate fechaInicioAgenda,
		@AuthenticationPrincipal CustomUserDetails usuario,
		RedirectAttributes redirectAttributes
	) {
		try {
			int cancelados = turnoService.cancelar(id, form, usuario.getId(), usuario.getRol());
			redirectAttributes.addFlashAttribute("bannerTipo", "exito");
			redirectAttributes.addFlashAttribute(
				"bannerMensaje",
				cancelados > 1
					? "Se cancelaron " + cancelados + " turnos de la serie y se liberaron sus horarios."
					: "Turno cancelado y horario liberado en la agenda."
			);
		} catch (ReglaNegocioException ex) {
			redirectAttributes.addFlashAttribute("bannerTipo", "error");
			redirectAttributes.addFlashAttribute("bannerMensaje", ex.getMessage());
		}
		return construirRedirectAgenda(canchaId, fechaInicioAgenda);
	}

	private void cargarAtributosDrawerNuevo(
		Model model,
		@Nullable CanchaSelectorView canchaActual,
		TurnoReservaForm form,
		List<DeporteCanchaOpcionView> deportes,
		List<AliasPagoView> aliasActivos,
		PreviewDisponibilidadView preview,
		@Nullable LocalDate fechaInicioAgenda
	) {
		model.addAttribute("canchaActual", canchaActual);
		model.addAttribute("reservaForm", form);
		model.addAttribute("deportesCancha", deportes);
		model.addAttribute("aliasActivos", aliasActivos);
		model.addAttribute("mediosPago", MedioPago.values());
		model.addAttribute("preview", preview);
		model.addAttribute("fechaInicioAgenda", fechaInicioAgenda != null ? fechaInicioAgenda : LocalDate.now());
	}

	private List<AliasPagoView> listarAliasActivos() {
		return complejoService.listarAlias().stream()
			.filter(AliasPagoView::activo)
			.toList();
	}

	private String construirRedirectAgenda(@Nullable Long canchaId, @Nullable LocalDate fechaInicioAgenda) {
		StringBuilder sb = new StringBuilder("redirect:/turnos");
		boolean tieneParam = false;
		if (canchaId != null) {
			sb.append("?canchaId=").append(canchaId);
			tieneParam = true;
		}
		if (fechaInicioAgenda != null) {
			sb.append(tieneParam ? "&" : "?").append("fechaInicio=").append(fechaInicioAgenda);
		}
		return sb.toString();
	}

}
