package com.bisontx.config;

import com.bisontx.complejo.model.entity.ConfiguracionComplejo;
import com.bisontx.complejo.repository.ConfiguracionComplejoRepository;
import com.bisontx.config.SeedProperties.SuperAdminSeed;
import com.bisontx.config.SeedProperties.UsuarioOpcionalSeed;
import com.bisontx.usuario.model.entity.RolUsuario;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(1)
public class SeedInicialConfig implements ApplicationRunner {

	private final UsuarioRepository usuarioRepository;
	private final ConfiguracionComplejoRepository configuracionComplejoRepository;
	private final PasswordEncoder passwordEncoder;
	private final SeedProperties seedProperties;

	public SeedInicialConfig(
		UsuarioRepository usuarioRepository,
		ConfiguracionComplejoRepository configuracionComplejoRepository,
		PasswordEncoder passwordEncoder,
		SeedProperties seedProperties
	) {
		this.usuarioRepository = usuarioRepository;
		this.configuracionComplejoRepository = configuracionComplejoRepository;
		this.passwordEncoder = passwordEncoder;
		this.seedProperties = seedProperties;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		SuperAdminSeed superAdmin = seedProperties.superAdmin();
		sembrarUsuarioSiNoExiste(
			superAdmin.email(),
			superAdmin.password(),
			superAdmin.nombre(),
			RolUsuario.SUPER_ADMIN,
			"Administrador Principal"
		);

		sembrarUsuarioOpcional(seedProperties.encargado(), RolUsuario.ENCARGADO, "Encargado General");
		sembrarUsuarioOpcional(seedProperties.recepcionista(), RolUsuario.RECEPCIONISTA, "Recepcionista Principal");

		if (configuracionComplejoRepository.count() == 0) {
			ConfiguracionComplejo complejo = new ConfiguracionComplejo(
				"Complejo Deportivo Bison-tx",
				"Dirección pendiente de configuración",
				"Teléfono pendiente",
				new BigDecimal("30.00"),
				15,
				24,
				"Las cancelaciones con menos de 24 horas de anticipación pueden retener la seña abonada."
			);
			configuracionComplejoRepository.save(complejo);
		}
	}

	private void sembrarUsuarioOpcional(
		@Nullable UsuarioOpcionalSeed seed,
		RolUsuario rol,
		String nombrePorDefecto
	) {
		if (seed == null || !seed.estaConfigurado()) {
			return;
		}
		String email = seed.email();
		String password = seed.password();
		if (email == null || password == null) {
			return;
		}
		sembrarUsuarioSiNoExiste(email, password, seed.nombre(), rol, nombrePorDefecto);
	}

	private void sembrarUsuarioSiNoExiste(
		String email,
		String password,
		@Nullable String nombre,
		RolUsuario rol,
		String nombrePorDefecto
	) {
		String emailNormalizado = email.trim().toLowerCase();
		if (usuarioRepository.existsByRol(rol) || usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
			return;
		}
		String nombreFinal = (nombre != null && !nombre.isBlank()) ? nombre.trim() : nombrePorDefecto;
		Usuario usuario = new Usuario(
			nombreFinal,
			"",
			emailNormalizado,
			null,
			null,
			passwordEncoder.encode(password),
			rol,
			false
		);
		usuarioRepository.save(usuario);
	}

}
