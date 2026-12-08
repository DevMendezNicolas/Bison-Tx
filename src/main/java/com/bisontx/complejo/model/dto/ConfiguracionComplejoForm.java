package com.bisontx.complejo.model.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;

public record ConfiguracionComplejoForm(
	@NotBlank(message = "El nombre del complejo es obligatorio")
	@Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
	String nombre,

	@Nullable
	@Size(max = 150, message = "La razón social no puede superar los 150 caracteres")
	String razonSocial,

	@Nullable
	@Size(max = 20, message = "El CUIT no puede superar los 20 caracteres")
	String cuit,

	@NotBlank(message = "La dirección es obligatoria")
	@Size(max = 200, message = "La dirección no puede superar los 200 caracteres")
	String direccion,

	@NotBlank(message = "El teléfono es obligatorio")
	@Size(max = 30, message = "El teléfono no puede superar los 30 caracteres")
	String telefono,

	@Nullable
	@Email(message = "El correo de contacto no tiene un formato válido")
	@Size(max = 120, message = "El correo no puede superar los 120 caracteres")
	String emailContacto,

	@Nullable
	@Size(max = 255, message = "La ruta del logo no puede superar los 255 caracteres")
	String logoRuta,

	@Nullable
	Boolean quitarLogo,

	@NotNull(message = "El porcentaje de seña sugerido es obligatorio")
	@DecimalMin(value = "0.00", message = "El porcentaje de seña no puede ser negativo")
	@DecimalMax(value = "100.00", message = "El porcentaje de seña no puede superar el 100%")
	BigDecimal porcentajeSenaSugerido,

	@Min(value = 0, message = "La tolerancia No-Show no puede ser negativa")
	@Max(value = 180, message = "La tolerancia No-Show no puede superar 180 minutos")
	int toleranciaNoShowMinutos,

	@Min(value = 0, message = "Las horas de anticipación no pueden ser negativas")
	@Max(value = 720, message = "Las horas de anticipación no pueden superar 720 horas")
	int horasAnticipacionCancelacion,

	@Nullable
	@Size(max = 2000, message = "Las políticas de cancelación no pueden superar los 2000 caracteres")
	String politicasCancelacion
) {

	public ConfiguracionComplejoForm {
		quitarLogo = Boolean.TRUE.equals(quitarLogo);
	}

	public boolean quitarLogoActivo() {
		return Boolean.TRUE.equals(quitarLogo);
	}

}
