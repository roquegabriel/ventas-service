package com.roque.ventas.dto.request;

import lombok.Data;

@Data
public class UsuarioRequestDTO {
    private String username;
    private String password;
    private String nombre;
    private String rol;
}

