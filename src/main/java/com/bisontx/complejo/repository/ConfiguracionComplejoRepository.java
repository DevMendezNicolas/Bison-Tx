package com.bisontx.complejo.repository;

import com.bisontx.complejo.model.entity.ConfiguracionComplejo;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConfiguracionComplejoRepository extends JpaRepository<ConfiguracionComplejo, Long> {

	Optional<ConfiguracionComplejo> findFirstByOrderByIdAsc();

}
