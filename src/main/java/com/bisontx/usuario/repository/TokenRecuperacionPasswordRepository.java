package com.bisontx.usuario.repository;

import com.bisontx.usuario.model.entity.TokenRecuperacionPassword;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRecuperacionPasswordRepository extends JpaRepository<TokenRecuperacionPassword, Long> {

	@Query("""
		SELECT t FROM TokenRecuperacionPassword t
		JOIN FETCH t.usuario u
		WHERE t.tokenHash = :tokenHash
		""")
	Optional<TokenRecuperacionPassword> buscarPorTokenHashConUsuario(@Param("tokenHash") String tokenHash);

	@Modifying
	@Query("""
		UPDATE TokenRecuperacionPassword t
		SET t.usadoEn = :ahora
		WHERE t.usuario.id = :usuarioId AND t.usadoEn IS NULL
		""")
	int invalidarPendientesDeUsuario(@Param("usuarioId") Long usuarioId, @Param("ahora") LocalDateTime ahora);

}
