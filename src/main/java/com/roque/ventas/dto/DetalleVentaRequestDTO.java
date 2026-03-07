package com.roque.ventas.dto;

import lombok.Data;

@Data
public class DetalleVentaRequestDTO {
    private Long productoId;
    private Integer cantidad;
}

