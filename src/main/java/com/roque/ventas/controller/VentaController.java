package com.roque.ventas.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roque.ventas.dto.request.VentaRequestDTO;
import com.roque.ventas.dto.response.VentaResponseDTO;
import com.roque.ventas.entity.DetalleVenta;
import com.roque.ventas.entity.Producto;
import com.roque.ventas.entity.Venta;
import com.roque.ventas.mapper.VentaMapper;
import com.roque.ventas.service.VentaService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final VentaMapper ventaMapper;

    @PostMapping
    public ResponseEntity<VentaResponseDTO> registrar(@Valid @RequestBody VentaRequestDTO dto) {

        // Convertimos los detalles del DTO a entidades mínimas
        List<DetalleVenta> detalles = dto.getDetalles().stream()
                .map(d -> DetalleVenta.builder()
                        .producto(Producto.builder().id(d.getProductoId()).build())
                        .cantidad(d.getCantidad())
                        .build()
                ).toList();

        Venta venta = ventaService.registrarVenta(
                dto.getClienteId(),
                dto.getUsuarioId(),
                detalles
        ); 

        return ResponseEntity.ok(ventaMapper.toResponse(venta));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                ventaMapper.toResponse(ventaService.obtenerPorId(id))
        );
    }

    @GetMapping
    public ResponseEntity<List<VentaResponseDTO>> listar() {
        return ResponseEntity.ok(
                ventaMapper.toResponseList(ventaService.listar())
        );
    }
}

