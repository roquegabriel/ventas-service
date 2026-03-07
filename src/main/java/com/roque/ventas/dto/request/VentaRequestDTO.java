package com.roque.ventas.dto.request;

import java.util.List;

import lombok.Data;

@Data
public class VentaRequestDTO {
    private Long clienteId;
    private Long usuarioId;
    private List<DetalleVentaRequestDTO> detalles;
}
