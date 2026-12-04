package com.bisontx.usuario.service;

import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.usuario.model.dto.MiPerfilForm;
import com.bisontx.usuario.model.dto.MiPerfilView;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.UsuarioRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PerfilUsuarioServiceImpl implements PerfilUsuarioService {

	private final UsuarioRepository usuarioRepository;
	private final PasswordEncoder passwordEncoder;

	public PerfilUsuarioServiceImpl(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
		this.usuarioRepository = usuarioRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional(readOnly = true)
	public MiPerfilView obtenerVistaPerfil(Long usuarioId) {
		Usuario usuario = buscarUsuario(usuarioId);
		return new MiPerfilView(
			usuario.getNombreCompleto(),
			usuario.getEmail(),
			usuario.getRol().getEtiqueta(),
			usuario.getUltimoAcceso()
		);
	}

	@Override
	@Transactional(readOnly = true)
	public MiPerfilForm obtenerFormularioPerfil(Long usuarioId) {
		Usuario usuario = buscarUsuario(usuarioId);
		return new MiPerfilForm(
			usuario.getNombre(),
			usuario.getApellido(),
			usuario.getEmail(),
			usuario.getDocumento(),
			usuario.getTelefono(),
			""
		);
	}

	@Override
	@Transactional
	public ResultadoActualizacionPerfil actualizarPerfil(Long usuarioId, MiPerfilForm form) {
		Usuario usuario = buscarUsuario(usuarioId);

		String nombreNormalizado = form.nombre().trim();
		String apellidoNormalizado = normalizarTexto(form.apellido());
		String emailNormalizado = form.email().trim().toLowerCase();
		String documentoNormalizado = normalizarTextoOpcional(form.documento());
		String telefonoNormalizado = normalizarTextoOpcional(form.telefono());

		boolean cambioEmail = !usuario.getEmail().equalsIgnoreCase(emailNormalizado);
		boolean cambioNombre = !usuario.getNombre().equals(nombreNormalizado)
			|| !usuario.getApellido().equals(apellidoNormalizado);

		if (cambioEmail) {
			String passwordActual = form.passwordActual();
			if (passwordActual == null || passwordActual.isBlank()) {
				throw new ReglaNegocioException(
					"Para modificar tu correo electrónico debés ingresar tu contraseña actual."
				);
			}
			if (!passwordEncoder.matches(passwordActual, usuario.getPasswordHash())) {
				throw new ReglaNegocioException(
					"La contraseña actual ingresada no es correcta para confirmar el cambio de correo."
				);
			}
			if (usuarioRepository.existsByEmailIgnoreCaseAndIdNot(emailNormalizado, usuario.getId())) {
				throw new ReglaNegocioException("Ya existe otro usuario registrado con ese correo electrónico.");
			}
		}

		if (documentoNormalizado != null
			&& usuarioRepository.existsByDocumentoAndIdNot(documentoNormalizado, usuario.getId())) {
			throw new ReglaNegocioException("Ya existe otro usuario registrado con ese documento.");
		}

		usuario.setNombre(nombreNormalizado);
		usuario.setApellido(apellidoNormalizado);
		usuario.setEmail(emailNormalizado);
		usuario.setDocumento(documentoNormalizado);
		usuario.setTelefono(telefonoNormalizado);

		if (cambioEmail) {
			usuario.incrementarTokenVersion();
		}

		Usuario guardado = usuarioRepository.save(usuario);
		return new ResultadoActualizacionPerfil(guardado, cambioEmail || cambioNombre);
	}

	private Usuario buscarUsuario(Long usuarioId) {
		return usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));
	}

	private String normalizarTexto(@Nullable String valor) {
		return valor == null ? "" : valor.trim();
	}

	@Nullable
	private String normalizarTextoOpcional(@Nullable String valor) {
		if (valor == null) {
			return null;
		}
		String limpio = valor.trim();
		return limpio.isEmpty() ? null : limpio;
	}

}
