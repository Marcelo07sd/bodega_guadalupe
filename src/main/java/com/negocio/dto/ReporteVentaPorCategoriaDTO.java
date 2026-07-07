package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Fila del reporte de ventas agrupadas por categoría de producto. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteVentaPorCategoriaDTO {
    private String categoria;
    private long unidadesVendidas;
    private BigDecimal total;
}
