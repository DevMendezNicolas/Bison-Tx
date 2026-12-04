package com.bisontx.usuario.service;

import com.bisontx.usuario.model.entity.TipoTokenRecuperacion;
import com.bisontx.usuario.model.entity.Usuario;
import org.jspecify.annotations.Nullable;

public interface RecuperacionPasswordService {

	String generarToken(Long usuarioId, TipoTokenRecuperacion tipo, @Nullable Long creadoPorUsuarioId);

	boolean tokenEsValido(String tokenPlano);

	void restablecerConToken(String tokenPlano, String nuevaPassword, String confirmacionPassword);

	Usuario cambiarPasswordPropia(
		Long usuarioId,
		String passwordActual,
		String nuevaPassword,
		String confirmacionPassword
	);

}
