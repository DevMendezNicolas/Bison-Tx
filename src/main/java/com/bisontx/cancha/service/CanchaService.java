package com.bisontx.cancha.service;

import com.bisontx.cancha.model.dto.CanchaFiltro;
import com.bisontx.cancha.model.dto.CanchaForm;
import com.bisontx.cancha.model.dto.CanchaResumenView;
import com.bisontx.cancha.model.dto.DeporteOpcionView;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

public interface CanchaService {

	Page<CanchaResumenView> listarPaginado(CanchaFiltro filtro, Pageable pageable);

	List<DeporteOpcionView> listarDeportesFiltro();

	CanchaForm obtenerFormularioNuevo();

	CanchaForm obtenerFormularioEdicion(Long id);

	void completarDatosFormulario(CanchaForm form);

	Long guardar(CanchaForm form, @Nullable MultipartFile archivoImagen);

	void cambiarEstado(Long id, boolean activo);

}
