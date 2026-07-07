package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Fila del reporte de ventas agrupadas por vendedor. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteVentaPorVendedorDTO {
    private String vendedor;
    private long cantidadVentas;
    private BigDecimal total;
}
