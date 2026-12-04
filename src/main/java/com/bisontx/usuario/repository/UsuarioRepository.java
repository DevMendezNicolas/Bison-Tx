package com.bisontx.usuario.repository;

import com.bisontx.usuario.model.entity.RolUsuario;
import com.bisontx.usuario.model.entity.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

	Optional<Usuario> findByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCase(String email);

	boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

	boolean existsByDocumentoAndIdNot(String documento, Long id);

	boolean existsByRol(RolUsuario rol);

}
