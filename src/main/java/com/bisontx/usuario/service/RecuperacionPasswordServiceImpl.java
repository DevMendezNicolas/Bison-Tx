package com.bisontx.usuario.service;

import com.bisontx.exception.ReglaNegocioException;
import com.bisontx.usuario.model.entity.TipoTokenRecuperacion;
import com.bisontx.usuario.model.entity.TokenRecuperacionPassword;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.TokenRecuperacionPasswordRepository;
import com.bisontx.usuario.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecuperacionPasswordServiceImpl implements RecuperacionPasswordService {

	private static final int MINUTOS_VIGENCIA_TOKEN = 30;
	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	private final UsuarioRepository usuarioRepository;
	private final TokenRecuperacionPasswordRepository tokenRepository;
	private final PasswordEncoder passwordEncoder;

	public RecuperacionPasswordServiceImpl(
		UsuarioRepository usuarioRepository,
		TokenRecuperacionPasswordRepository tokenRepository,
		PasswordEncoder passwordEncoder
	) {
		this.usuarioRepository = usuarioRepository;
		this.tokenRepository = tokenRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public String generarToken(Long usuarioId, TipoTokenRecuperacion tipo, @Nullable Long creadoPorUsuarioId) {
		Usuario usuario = usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ReglaNegocioException("El usuario seleccionado no existe."));
		if (!usuario.isActivo()) {
			throw new ReglaNegocioException("No se puede generar un enlace para un usuario desactivado.");
		}

		Usuario creador = creadoPorUsuarioId != null
			? usuarioRepository.findById(creadoPorUsuarioId).orElse(null)
			: null;

		LocalDateTime ahora = LocalDateTime.now();
		tokenRepository.invalidarPendientesDeUsuario(usuario.getId(), ahora);

		byte[] bytes = new byte[32];
		SECURE_RANDOM.nextBytes(bytes);
		String tokenPlano = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		String tokenHash = calcularSha256Hex(tokenPlano);

		TokenRecuperacionPassword entidad = new TokenRecuperacionPassword(
			usuario,
			tokenHash,
			tipo,
			ahora.plusMinutes(MINUTOS_VIGENCIA_TOKEN),
			creador
		);
		tokenRepository.save(entidad);
		return tokenPlano;
	}

	@Override
	@Transactional(readOnly = true)
	public boolean tokenEsValido(String tokenPlano) {
		if (tokenPlano == null || tokenPlano.isBlank()) {
			return false;
		}
		String tokenHash = calcularSha256Hex(tokenPlano.trim());
		LocalDateTime ahora = LocalDateTime.now();
		return tokenRepository.buscarPorTokenHashConUsuario(tokenHash)
			.map(token -> token.estaVigente(ahora) && token.getUsuario().isActivo())
			.orElse(false);
	}

	@Override
	@Transactional
	public void restablecerConToken(String tokenPlano, String nuevaPassword, String confirmacionPassword) {
		validarConfirmacion(nuevaPassword, confirmacionPassword);
		String tokenHash = calcularSha256Hex(tokenPlano.trim());
		TokenRecuperacionPassword token = tokenRepository.buscarPorTokenHashConUsuario(tokenHash)
			.orElseThrow(() -> new ReglaNegocioException("El enlace de recuperación es inválido o ya expiró."));

		LocalDateTime ahora = LocalDateTime.now();
		if (!token.estaVigente(ahora)) {
			throw new ReglaNegocioException("El enlace de recuperación ya fue utilizado o expiró.");
		}

		Usuario usuario = token.getUsuario();
		if (!usuario.isActivo()) {
			throw new ReglaNegocioException("La cuenta se encuentra desactivada. Consultá con el Super Administrador.");
		}

		usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword));
		usuario.setDebeCambiarPassword(false);
		usuario.incrementarTokenVersion();
		usuarioRepository.save(usuario);

		token.marcarUsado(ahora);
		tokenRepository.save(token);
		tokenRepository.invalidarPendientesDeUsuario(usuario.getId(), ahora);
	}

	@Override
	@Transactional
	public Usuario cambiarPasswordPropia(
		Long usuarioId,
		String passwordActual,
		String nuevaPassword,
		String confirmacionPassword
	) {
		validarConfirmacion(nuevaPassword, confirmacionPassword);
		Usuario usuario = usuarioRepository.findById(usuarioId)
			.orElseThrow(() -> new ReglaNegocioException("Usuario no encontrado."));

		if (!passwordEncoder.matches(passwordActual, usuario.getPasswordHash())) {
			throw new ReglaNegocioException("La contraseña actual ingresada no es correcta.");
		}
		if (passwordEncoder.matches(nuevaPassword, usuario.getPasswordHash())) {
			throw new ReglaNegocioException("La nueva contraseña debe ser diferente a la actual.");
		}

		usuario.setPasswordHash(passwordEncoder.encode(nuevaPassword));
		usuario.setDebeCambiarPassword(false);
		usuario.incrementarTokenVersion();
		Usuario guardado = usuarioRepository.save(usuario);
		tokenRepository.invalidarPendientesDeUsuario(guardado.getId(), LocalDateTime.now());
		return guardado;
	}

	private void validarConfirmacion(String nuevaPassword, String confirmacionPassword) {
		if (!nuevaPassword.equals(confirmacionPassword)) {
			throw new ReglaNegocioException("La confirmación no coincide con la nueva contraseña.");
		}
	}

	private String calcularSha256Hex(String valor) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(valor.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hash);
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("Algoritmo SHA-256 no disponible en la JVM.", ex);
		}
	}

}
