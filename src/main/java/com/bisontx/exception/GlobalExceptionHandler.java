package com.bisontx.exception;

import com.bisontx.complejo.model.dto.ComplejoMarcaView;
import com.bisontx.complejo.service.ComplejoService;
import com.bisontx.security.CustomUserDetails;
import jakarta.persistence.OptimisticLockException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

	private final ComplejoService complejoService;

	public GlobalExceptionHandler(ComplejoService complejoService) {
		this.complejoService = complejoService;
	}

	@ModelAttribute("usuarioActual")
	@Nullable
	public CustomUserDetails usuarioActual(@AuthenticationPrincipal @Nullable CustomUserDetails usuarioActual) {
		return usuarioActual;
	}

	@ModelAttribute("complejoMarca")
	public ComplejoMarcaView complejoMarca() {
		return complejoService.obtenerMarcaPublica();
	}

	@ExceptionHandler(MaxUploadSizeExceededException.class)
	public ModelAndView manejarArchivoMuyGrande(
		MaxUploadSizeExceededException ex,
		HttpServletRequest request,
		HttpServletResponse response
	) {
		return responderError(
			request,
			response,
			HttpServletResponse.SC_BAD_REQUEST,
			"Archivo demasiado pesado",
			"La imagen seleccionada supera el límite máximo permitido de 5 MB."
		);
	}

	@ExceptionHandler(ReglaNegocioException.class)
	public ModelAndView manejarReglaNegocio(
		ReglaNegocioException ex,
		HttpServletRequest request,
		HttpServletResponse response
	) {
		return responderError(
			request,
			response,
			HttpServletResponse.SC_BAD_REQUEST,
			"Operación no permitida",
			ex.getMessage()
		);
	}

	@ExceptionHandler({ OptimisticLockingFailureException.class, OptimisticLockException.class })
	public ModelAndView manejarConcurrencia(
		Exception ex,
		HttpServletRequest request,
		HttpServletResponse response
	) {
		return responderError(
			request,
			response,
			HttpServletResponse.SC_CONFLICT,
			"Edición simultánea detectada",
			"Otro operador modificó este registro al mismo tiempo. Recargá la vista e intentá nuevamente."
		);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ModelAndView manejarIntegridad(
		DataIntegrityViolationException ex,
		HttpServletRequest request,
		HttpServletResponse response
	) {
		return responderError(
			request,
			response,
			HttpServletResponse.SC_CONFLICT,
			"Conflicto de integridad en los datos",
			"No se pudo completar la operación porque los datos entran en conflicto con un registro existente."
		);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ModelAndView manejarParametroInvalido(
		MethodArgumentTypeMismatchException ex,
		HttpServletRequest request,
		HttpServletResponse response
	) {
		return responderError(
			request,
			response,
			HttpServletResponse.SC_BAD_REQUEST,
			"Parámetro inválido",
			"El parámetro recibido en la solicitud no tiene un formato válido."
		);
	}

	private ModelAndView responderError(
		HttpServletRequest request,
		HttpServletResponse response,
		int statusSsr,
		String titulo,
		@Nullable String mensaje
	) {
		boolean esHtmx = "true".equalsIgnoreCase(request.getHeader("HX-Request"));
		if (esHtmx) {
			response.setStatus(HttpServletResponse.SC_OK);
			ModelAndView mav = new ModelAndView("fragments/error-htmx :: alertaError");
			mav.addObject("errorTitulo", titulo);
			mav.addObject("errorMensaje", mensaje != null ? mensaje : "Error al procesar la solicitud.");
			return mav;
		}

		response.setStatus(statusSsr);
		ModelAndView mav = new ModelAndView("error/operacion");
		mav.addObject("errorTitulo", titulo);
		mav.addObject("errorMensaje", mensaje != null ? mensaje : "Ocurrió un error al procesar la solicitud.");
		return mav;
	}

}
