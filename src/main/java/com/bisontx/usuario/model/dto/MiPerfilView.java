package com.bisontx.usuario.model.dto;

import java.time.LocalDateTime;
import org.jspecify.annotations.Nullable;

public record MiPerfilView(
	String nombreCompleto,
	String email,
	String rolEtiqueta,
	@Nullable LocalDateTime ultimoAcceso
) {
}
