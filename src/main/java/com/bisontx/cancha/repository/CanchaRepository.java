package com.bisontx.cancha.repository;

import com.bisontx.cancha.model.entity.Cancha;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CanchaRepository extends JpaRepository<Cancha, Long>, CanchaRepositoryCustom {

	boolean existsByNombreIgnoreCase(String nombre);

	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

	List<Cancha> findByActivoTrueOrderByNombreAsc();

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT c FROM Cancha c WHERE c.id = :id")
	Optional<Cancha> findByIdForUpdate(@Param("id") Long id);

}
