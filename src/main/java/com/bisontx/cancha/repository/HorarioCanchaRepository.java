package com.bisontx.cancha.repository;

import com.bisontx.cancha.model.entity.HorarioCancha;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HorarioCanchaRepository extends JpaRepository<HorarioCancha, Long> {

	List<HorarioCancha> findByCanchaIdIn(Collection<Long> canchaIds);

	List<HorarioCancha> findByCanchaId(Long canchaId);

}
