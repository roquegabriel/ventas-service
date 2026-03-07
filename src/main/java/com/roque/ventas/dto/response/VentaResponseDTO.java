package com.roque.ventas.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import lombok.Data;

@Data
public class VentaResponseDTO {
    private Long id;
    private LocalDate fecha;
    private BigDecimal total;
    private ClienteResponseDTO cliente;
    private UsuarioResponseDTO usuario;
    private List<DetalleVentaResponseDTO> detalles;
}
