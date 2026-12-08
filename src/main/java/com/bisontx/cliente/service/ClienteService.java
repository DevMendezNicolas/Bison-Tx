package com.bisontx.cliente.service;

import com.bisontx.cliente.model.dto.ClienteAutocompletarView;
import com.bisontx.cliente.model.dto.ClienteDatosReserva;
import com.bisontx.cliente.model.entity.Cliente;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ClienteService {

	Page<ClienteAutocompletarView> buscarParaAutocompletado(@Nullable String termino, Pageable pageable);

	@Nullable
	ClienteAutocompletarView buscarCoincidenciaPorTelefono(@Nullable String telefono);

	Cliente resolverORegistrarDesdeReserva(ClienteDatosReserva datos);

}
