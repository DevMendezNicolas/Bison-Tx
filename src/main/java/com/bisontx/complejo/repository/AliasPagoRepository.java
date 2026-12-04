package com.bisontx.complejo.repository;

import com.bisontx.complejo.model.entity.AliasPago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AliasPagoRepository extends JpaRepository<AliasPago, Long> {

	List<AliasPago> findByActivoTrueOrderByEsPrincipalDescAliasAsc();

	boolean existsByAliasIgnoreCase(String alias);

}
