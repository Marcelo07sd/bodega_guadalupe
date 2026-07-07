package com.negocio.dto;

import com.negocio.entity.Rol;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO de salida del login: token JWT + datos básicos del usuario para pintar el sidebar. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginResponse {

    private String token;
    private Long id;
    private String nombre;
    private String usuario;
    private Rol rol;
}
