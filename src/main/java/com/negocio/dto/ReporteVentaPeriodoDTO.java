package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Fila genérica para reportes agrupados por periodo (día, mes o año). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteVentaPeriodoDTO {
    private String periodo;          // "2026-06-30", "2026-06" o "2026"
    private long cantidadVentas;
    private BigDecimal total;
}
