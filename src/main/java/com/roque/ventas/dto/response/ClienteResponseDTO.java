package com.roque.ventas.dto.response;

import java.time.LocalDateTime;

import lombok.Data;

@Data
public class ClienteResponseDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String direccion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

