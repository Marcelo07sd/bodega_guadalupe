package com.negocio.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** DTO de entrada para el login. */
@Data
public class LoginRequest {

    @NotBlank(message = "El usuario es obligatorio")
    private String usuario;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}
