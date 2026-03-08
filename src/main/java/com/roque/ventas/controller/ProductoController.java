package com.roque.ventas.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roque.ventas.dto.request.ProductoRequestDTO;
import com.roque.ventas.dto.response.ProductoResponseDTO;
import com.roque.ventas.entity.Producto;
import com.roque.ventas.mapper.ProductoMapper;
import com.roque.ventas.service.ProductoService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;
    private final ProductoMapper productoMapper;

    @PostMapping
    public ResponseEntity<ProductoResponseDTO> crear(@Valid @RequestBody ProductoRequestDTO dto) {
        Producto producto = productoMapper.toEntity(dto);
        Producto creado = productoService.crearProducto(producto);
        return ResponseEntity.ok(productoMapper.toResponse(creado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                productoMapper.toResponse(productoService.obtenerPorId(id))
        );
    }

    @GetMapping
    public ResponseEntity<List<ProductoResponseDTO>> listar() {
        return ResponseEntity.ok(
                productoMapper.toResponseList(productoService.listar())
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDTO> actualizar(
            @PathVariable Long id,
            @RequestBody ProductoRequestDTO dto) {

        Producto actualizado = productoService.actualizar(id, productoMapper.toEntity(dto));
        return ResponseEntity.ok(productoMapper.toResponse(actualizado));
    }
}

