package com.bisontx.cancha.repository;

import com.bisontx.cancha.model.entity.Cancha;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CanchaRepository extends JpaRepository<Cancha, Long>, CanchaRepositoryCustom {

	boolean existsByNombreIgnoreCase(String nombre);

	boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);

	List<Cancha> findByActivoTrueOrderByNombreAsc();

}
