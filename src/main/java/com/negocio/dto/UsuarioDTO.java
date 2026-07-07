package com.negocio.dto;

import com.negocio.entity.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO de salida para Usuario. Nunca incluye el password. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDTO {

    private Long id;
    private String nombre;
    private String usuario;
    private Rol rol;
    private Boolean activo;
}
