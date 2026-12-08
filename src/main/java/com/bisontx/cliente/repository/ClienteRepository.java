package com.bisontx.cliente.repository;

import com.bisontx.cliente.model.entity.Cliente;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

	Optional<Cliente> findByTelefonoNormalizado(String telefonoNormalizado);

	Optional<Cliente> findByDni(String dni);

	@Query("""
		SELECT c
		FROM Cliente c
		WHERE c.activo = true
		  AND (
		      LOWER(c.nombre) LIKE LOWER(CONCAT('%', :termino, '%'))
		      OR LOWER(c.apellido) LIKE LOWER(CONCAT('%', :termino, '%'))
		      OR LOWER(CONCAT(c.nombre, ' ', c.apellido)) LIKE LOWER(CONCAT('%', :termino, '%'))
		      OR c.telefono LIKE CONCAT('%', :termino, '%')
		      OR (:soloDigitos <> '' AND c.telefonoNormalizado LIKE CONCAT('%', :soloDigitos, '%'))
		      OR (c.dni IS NOT NULL AND UPPER(c.dni) LIKE UPPER(CONCAT('%', :termino, '%')))
		  )
		ORDER BY c.apellido ASC, c.nombre ASC
		""")
	Page<Cliente> buscarActivosPorTermino(
		@Param("termino") String termino,
		@Param("soloDigitos") String soloDigitos,
		Pageable pageable
	);

	Page<Cliente> findByActivoTrueOrderByApellidoAscNombreAsc(Pageable pageable);

}
