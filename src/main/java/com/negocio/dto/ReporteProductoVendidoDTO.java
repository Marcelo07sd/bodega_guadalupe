package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Fila del reporte de productos más/menos vendidos. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteProductoVendidoDTO {
    private String producto;
    private long unidadesVendidas;
    private BigDecimal totalIngresos;
}
