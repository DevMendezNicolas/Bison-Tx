package com.bisontx.cancha.repository;

import com.bisontx.cancha.model.dto.CanchaFiltro;
import com.bisontx.cancha.model.entity.Cancha;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CanchaRepositoryCustom {

	Page<Cancha> buscarPaginado(CanchaFiltro filtro, Pageable pageable);

}
