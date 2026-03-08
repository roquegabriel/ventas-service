package com.roque.ventas.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Schema(description = "Datos para crear un cliente")
@Data
public class ClienteRequestDTO {

	@Schema(example = "Juan")
    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

	@Schema(example = "Pérez")
    @NotBlank(message = "El apellido es obligatorio")
    private String apellido;

	@Schema(example = "juan.perez@mail.com")
    @Email(message = "El email no es válido")
    @NotBlank(message = "El email es obligatorio")
    private String email;

	@Schema(example = "0981123456")
    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

	@Schema(example = "Av. Principal 123")
    @NotBlank(message = "La dirección es obligatoria")
    private String direccion;
    
}

