package com.bisontx.cancha.repository;

import com.bisontx.cancha.model.entity.CanchaDeporte;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CanchaDeporteRepository extends JpaRepository<CanchaDeporte, Long> {

	@Query("""
		SELECT cd
		FROM CanchaDeporte cd
		JOIN FETCH cd.deporte d
		WHERE cd.cancha.id IN :canchaIds
		  AND cd.activo = true
		  AND d.activo = true
		ORDER BY d.nombre ASC
		""")
	List<CanchaDeporte> findActivosConDeporteByCanchaIdIn(@Param("canchaIds") Collection<Long> canchaIds);

	@Query("""
		SELECT cd
		FROM CanchaDeporte cd
		JOIN FETCH cd.deporte d
		WHERE cd.cancha.id = :canchaId
		ORDER BY d.nombre ASC
		""")
	List<CanchaDeporte> findAllConDeporteByCanchaId(@Param("canchaId") Long canchaId);

}
