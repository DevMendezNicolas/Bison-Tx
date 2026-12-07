package com.bisontx.cliente.service;

import com.bisontx.cliente.model.dto.ClienteAutocompletarView;
import com.bisontx.cliente.model.dto.ClienteDatosReserva;
import com.bisontx.cliente.model.entity.Cliente;
import com.bisontx.cliente.repository.ClienteRepository;
import com.bisontx.exception.ReglaNegocioException;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteServiceImpl implements ClienteService {

	private static final int MAX_PAGE_SIZE = 50;

	private final ClienteRepository clienteRepository;

	public ClienteServiceImpl(ClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	@Override
	@Transactional(readOnly = true)
	public Page<ClienteAutocompletarView> buscarParaAutocompletado(@Nullable String termino, Pageable pageable) {
		int size = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
		Pageable limitado = PageRequest.of(Math.max(pageable.getPageNumber(), 0), size);
		String limpio = termino != null ? termino.trim() : "";

		Page<Cliente> pagina = limpio.isEmpty()
			? clienteRepository.findByActivoTrueOrderByApellidoAscNombreAsc(limitado)
			: clienteRepository.buscarActivosPorTermino(limpio, Cliente.normalizarTelefono(limpio), limitado);

		return pagina.map(this::aAutocompletarView);
	}

	@Override
	@Transactional(readOnly = true)
	@Nullable
	public ClienteAutocompletarView buscarCoincidenciaPorTelefono(@Nullable String telefono) {
		String normalizado = Cliente.normalizarTelefono(telefono);
		if (normalizado.length() < 6) {
			return null;
		}
		return clienteRepository.findByTelefonoNormalizado(normalizado)
			.map(this::aAutocompletarView)
			.orElse(null);
	}

	@Override
	@Transactional
	public Cliente resolverORegistrarDesdeReserva(ClienteDatosReserva datos) {
		if (datos.clienteId() != null) {
			Cliente existente = clienteRepository.findById(datos.clienteId())
				.orElseThrow(() -> new ReglaNegocioException("El cliente seleccionado no existe."));
			if (!existente.isActivo()) {
				throw new ReglaNegocioException(
					"El cliente " + existente.getNombreCompleto() + " está inactivo y no puede asociarse a un turno."
				);
			}
			return existente;
		}

		String nombre = datos.nombre() != null ? datos.nombre().trim() : "";
		String apellido = datos.apellido() != null ? datos.apellido().trim() : "";
		String telefono = datos.telefono() != null ? datos.telefono().trim() : "";
		String telefonoNormalizado = Cliente.normalizarTelefono(telefono);

		if (nombre.isEmpty() || apellido.isEmpty() || telefono.isEmpty()) {
			throw new ReglaNegocioException(
				"Para registrar un cliente nuevo debés completar nombre, apellido y número de teléfono."
			);
		}
		if (telefonoNormalizado.length() < 6) {
			throw new ReglaNegocioException(
				"Ingresá un número de teléfono válido (al menos 6 dígitos)."
			);
		}

		Optional<Cliente> porTelefono = clienteRepository.findByTelefonoNormalizado(telefonoNormalizado);
		if (porTelefono.isPresent()) {
			Cliente existente = porTelefono.get();
			throw new ReglaNegocioException(
				"Ya existe un cliente registrado con ese teléfono: "
					+ existente.getNombreCompleto()
					+ " (" + existente.getTelefono() + "). Seleccionalo desde el buscador para evitar duplicados."
			);
		}

		String dniNormalizado = Cliente.normalizarDni(datos.dni());
		if (dniNormalizado != null) {
			Optional<Cliente> porDni = clienteRepository.findByDni(dniNormalizado);
			if (porDni.isPresent()) {
				Cliente existente = porDni.get();
				throw new ReglaNegocioException(
					"Ya existe un cliente registrado con el DNI " + dniNormalizado
						+ " (" + existente.getNombreCompleto() + "). Seleccionalo para evitar duplicados."
				);
			}
		}

		Cliente nuevo = new Cliente(nombre, apellido, telefono, datos.email(), dniNormalizado, null);
		return clienteRepository.save(nuevo);
	}

	private ClienteAutocompletarView aAutocompletarView(Cliente cliente) {
		return new ClienteAutocompletarView(
			cliente.getId(),
			cliente.getNombre(),
			cliente.getApellido(),
			cliente.getNombreCompleto(),
			cliente.getTelefono(),
			cliente.getEmail(),
			cliente.getDni(),
			cliente.isActivo()
		);
	}

}
