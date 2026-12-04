package com.bisontx.deporte.model.dto;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record AgregarSugeridosForm(
	@Nullable List<String> codigosSeleccionados
) {

	public List<String> codigosSeguros() {
		return codigosSeleccionados == null ? List.of() : codigosSeleccionados;
	}

}
