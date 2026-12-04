package com.bisontx.deporte.repository;

import com.bisontx.deporte.model.entity.Deporte;
import java.util.Collection;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeporteRepository extends JpaRepository<Deporte, Long> {

	List<Deporte> findByActivoTrueOrderByNombreAsc();

	List<Deporte> findAllByOrderByNombreAsc();

	boolean existsByNombreIgnoreCase(String nombre);

	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

	@Query("""
		SELECT d FROM Deporte d
		WHERE (:texto IS NULL
			   OR LOWER(d.nombre) LIKE LOWER(CONCAT('%', :texto, '%'))
			   OR LOWER(COALESCE(d.descripcion, '')) LIKE LOWER(CONCAT('%', :texto, '%')))
		  AND (:soloActivos IS NULL OR d.activo = :soloActivos)
		ORDER BY d.activo DESC, d.nombre ASC
		""")
	Page<Deporte> buscarPaginado(
		@Param("texto") @Nullable String texto,
		@Param("soloActivos") @Nullable Boolean soloActivos,
		Pageable pageable
	);

	@Query(
		value = """
			SELECT cd.deporte_id, COUNT(DISTINCT cd.cancha_id)
			FROM cancha_deporte cd
			INNER JOIN canchas c ON c.id = cd.cancha_id
			WHERE cd.activo = b'1'
			  AND c.activo = b'1'
			  AND cd.deporte_id IN (:deporteIds)
			GROUP BY cd.deporte_id
			""",
		nativeQuery = true
	)
	List<Object[]> contarCanchasActivasPorDeporte(@Param("deporteIds") Collection<Long> deporteIds);

	@Modifying
	@Query(
		value = """
			UPDATE cancha_deporte
			SET activo = b'0',
			    version = version + 1,
			    fecha_actualizacion = NOW(6),
			    actualizado_por = :actualizadoPor
			WHERE deporte_id = :deporteId
			  AND activo = b'1'
			""",
		nativeQuery = true
	)
	int desactivarAsignacionesEnCanchas(
		@Param("deporteId") Long deporteId,
		@Param("actualizadoPor") String actualizadoPor
	);

}
