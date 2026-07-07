package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** Fila del reporte de ventas agrupadas por método de pago, con porcentaje sobre el total. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteVentaPorTipoPagoDTO {
    private String tipoPago;
    private long cantidadVentas;
    private BigDecimal total;
    private double porcentaje;
}
