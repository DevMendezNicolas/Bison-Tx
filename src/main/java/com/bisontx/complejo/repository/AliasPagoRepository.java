package com.bisontx.complejo.repository;

import com.bisontx.complejo.model.entity.AliasPago;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AliasPagoRepository extends JpaRepository<AliasPago, Long> {

	List<AliasPago> findByActivoTrueOrderByEsPrincipalDescAliasAsc();

	List<AliasPago> findAllByOrderByActivoDescEsPrincipalDescAliasAsc();

	boolean existsByAliasIgnoreCase(String alias);

	boolean existsByAliasIgnoreCaseAndIdNot(String alias, Long id);

	boolean existsByCbuCvu(String cbuCvu);

	boolean existsByCbuCvuAndIdNot(String cbuCvu, Long id);

}
