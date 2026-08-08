package com.roque.ventas.infrastructure.adapter.in.web;

import com.roque.ventas.application.port.in.CrearVentaUseCase;
import com.roque.ventas.dto.request.VentaRequestDTO;
import com.roque.ventas.dto.response.VentaResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final CrearVentaUseCase crearVentaUseCase;

    @PostMapping
    public VentaResponseDTO registrar(@RequestBody VentaRequestDTO request) {
        return crearVentaUseCase.registrarVenta(request);
    }
}
