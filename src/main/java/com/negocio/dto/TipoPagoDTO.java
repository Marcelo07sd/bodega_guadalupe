package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** DTO de salida para los métodos de pago (Efectivo, Yape, Plin). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TipoPagoDTO {
    private Long id;
    private String nombre;
}
