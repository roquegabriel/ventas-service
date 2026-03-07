package com.roque.ventas.dto.request;

import lombok.Data;

@Data
public class ClienteRequestDTO {
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
    private String direccion;
}
