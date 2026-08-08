package com.roque.ventas.application.port.in;

import com.roque.ventas.dto.request.VentaRequestDTO;
import com.roque.ventas.dto.response.VentaResponseDTO;

public interface CrearVentaUseCase {
	VentaResponseDTO registrarVenta(VentaRequestDTO request);
}