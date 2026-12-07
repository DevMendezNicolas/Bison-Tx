package com.bisontx.pago.repository;

import com.bisontx.pago.model.entity.Pago;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PagoRepository extends JpaRepository<Pago, Long> {

	@Query("""
		SELECT p
		FROM Pago p
		JOIN FETCH p.usuario u
		LEFT JOIN FETCH p.aliasPago a
		WHERE p.turno.id = :turnoId
		ORDER BY p.fechaMovimiento ASC, p.id ASC
		""")
	List<Pago> findByTurnoIdConDetalle(@Param("turnoId") Long turnoId);

	Page<Pago> findByTurnoIdOrderByFechaMovimientoDesc(Long turnoId, Pageable pageable);

}
