package com.bisontx.cliente.controller;

import com.bisontx.cliente.model.dto.ClienteAutocompletarView;
import com.bisontx.cliente.service.ClienteService;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/clientes")
public class ClienteController {

	private final ClienteService clienteService;

	public ClienteController(ClienteService clienteService) {
		this.clienteService = clienteService;
	}

	@GetMapping("/autocompletar")
	public String autocompletar(
		@RequestParam(name = "q", required = false) @Nullable String termino,
		Model model
	) {
		String limpio = termino != null ? termino.trim() : "";
		Page<ClienteAutocompletarView> resultados = limpio.length() < 2
			? Page.empty()
			: clienteService.buscarParaAutocompletado(limpio, PageRequest.of(0, 6));
		model.addAttribute("terminoBusqueda", limpio);
		model.addAttribute("clientesEncontrados", resultados.getContent());
		return "turno/fragments/cliente-busqueda :: resultadosBusqueda";
	}

	@GetMapping("/verificar-telefono")
	public String verificarTelefono(
		@RequestParam(name = "clienteTelefono", required = false) @Nullable String telefono,
		@RequestParam(name = "clienteId", required = false) @Nullable Long clienteIdSeleccionado,
		Model model
	) {
		ClienteAutocompletarView coincidencia = clienteService.buscarCoincidenciaPorTelefono(telefono);
		boolean mostrarAlerta = coincidencia != null
			&& (clienteIdSeleccionado == null || !clienteIdSeleccionado.equals(coincidencia.id()));
		model.addAttribute("clienteCoincidente", mostrarAlerta ? coincidencia : null);
		return "turno/fragments/cliente-busqueda :: alertaTelefono";
	}

}
