package com.bisontx.deporte.service;

import com.bisontx.deporte.model.dto.DeporteForm;
import com.bisontx.deporte.model.dto.DeporteSugeridoView;
import com.bisontx.deporte.model.dto.DeporteView;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface DeporteService {

	Page<DeporteView> listarPaginado(@Nullable String texto, @Nullable Boolean soloActivos, Pageable pageable);

	List<DeporteSugeridoView> listarSugeridosDisponibles();

	int agregarSugeridos(List<String> codigos);

	DeporteForm obtenerFormulario(Long id);

	void guardar(DeporteForm form, @Nullable MultipartFile archivoImagen);

	int cambiarEstado(Long id, boolean activo);

}
