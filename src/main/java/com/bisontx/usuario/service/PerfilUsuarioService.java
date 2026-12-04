package com.bisontx.usuario.service;

import com.bisontx.usuario.model.dto.MiPerfilForm;
import com.bisontx.usuario.model.dto.MiPerfilView;
import com.bisontx.usuario.model.entity.Usuario;

public interface PerfilUsuarioService {

	record ResultadoActualizacionPerfil(Usuario usuario, boolean tokenRenovado) {
	}

	MiPerfilView obtenerVistaPerfil(Long usuarioId);

	MiPerfilForm obtenerFormularioPerfil(Long usuarioId);

	ResultadoActualizacionPerfil actualizarPerfil(Long usuarioId, MiPerfilForm form);

}
