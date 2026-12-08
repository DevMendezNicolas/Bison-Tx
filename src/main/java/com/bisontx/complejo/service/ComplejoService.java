package com.bisontx.complejo.service;

import com.bisontx.complejo.model.dto.AliasPagoForm;
import com.bisontx.complejo.model.dto.AliasPagoView;
import com.bisontx.complejo.model.dto.ComplejoMarcaView;
import com.bisontx.complejo.model.dto.ConfiguracionComplejoForm;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.web.multipart.MultipartFile;

public interface ComplejoService {

	ComplejoMarcaView obtenerMarcaPublica();

	ConfiguracionComplejoForm obtenerFormularioConfiguracion();

	void actualizarConfiguracion(ConfiguracionComplejoForm form, @Nullable MultipartFile archivoLogo);

	List<AliasPagoView> listarAlias();

	AliasPagoForm obtenerFormularioAlias(Long aliasId);

	void guardarAlias(AliasPagoForm form);

	void marcarComoPrincipal(Long aliasId);

	void cambiarEstadoAlias(Long aliasId, boolean activo);

}
