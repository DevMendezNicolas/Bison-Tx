package com.bisontx.config;

import com.bisontx.usuario.model.entity.RolUsuario;
import com.bisontx.usuario.model.entity.Usuario;
import com.bisontx.usuario.repository.UsuarioRepository;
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
	private final PasswordEncoder passwordEncoder;
	private final SeedProperties seedProperties;

	public SeedInicialConfig(
		UsuarioRepository usuarioRepository,
		PasswordEncoder passwordEncoder,
		SeedProperties seedProperties
	) {
		this.usuarioRepository = usuarioRepository;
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
				emailNormalizado,
				null,
				passwordEncoder.encode(seedProperties.password()),
				RolUsuario.SUPER_ADMIN
			);
			usuarioRepository.save(superAdmin);
		}
	}

}
