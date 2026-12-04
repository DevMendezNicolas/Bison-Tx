package com.bisontx.config;

import com.bisontx.complejo.model.entity.ConfiguracionComplejo;
import com.bisontx.complejo.repository.ConfiguracionComplejoRepository;
import com.bisontx.usuario.model.entity.RolUsuario;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.UsuarioRepository;
import java.math.BigDecimal;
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
		String emailNormalizado = seedProperties.email().trim().toLowerCase();
		if (!usuarioRepository.existsByRol(RolUsuario.SUPER_ADMIN)
			&& !usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
			Usuario superAdmin = new Usuario(
				seedProperties.nombre().trim(),
				"",
				emailNormalizado,
				null,
				null,
				passwordEncoder.encode(seedProperties.password()),
				RolUsuario.SUPER_ADMIN,
				false
			);
			usuarioRepository.save(superAdmin);
		}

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

}
