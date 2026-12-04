package com.bisontx.complejo.service;

import com.bisontx.complejo.model.dto.AliasPagoForm;
import com.bisontx.complejo.model.dto.AliasPagoView;
import com.bisontx.complejo.model.dto.ConfiguracionComplejoForm;
import java.util.List;

public interface ComplejoService {

	ConfiguracionComplejoForm obtenerFormularioConfiguracion();

	void actualizarConfiguracion(ConfiguracionComplejoForm form);

	List<AliasPagoView> listarAlias();

	AliasPagoForm obtenerFormularioAlias(Long aliasId);

	void guardarAlias(AliasPagoForm form);

	void marcarComoPrincipal(Long aliasId);

	void cambiarEstadoAlias(Long aliasId, boolean activo);

}
