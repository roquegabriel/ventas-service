package com.roque.ventas.application.port.in;

import com.roque.ventas.dto.response.VentaResponseDTO;

public interface ObtenerVentaUseCase {
	VentaResponseDTO obtenerPorId(Long id);
}
