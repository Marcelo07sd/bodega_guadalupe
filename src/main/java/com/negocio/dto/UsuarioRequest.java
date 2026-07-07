package com.negocio.dto;

import com.negocio.entity.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO de entrada para crear/editar un usuario.
 * El password es obligatorio al crear; al editar puede omitirse para no cambiarlo
 * (la lógica de "mantener password actual si viene vacío" se resuelve en el service).
 */
@Data
public class UsuarioRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El usuario es obligatorio")
    private String usuario;

    private String password;

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;
}
