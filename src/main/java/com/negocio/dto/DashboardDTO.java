package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** DTO con todos los indicadores que se muestran como tarjetas en el panel principal. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardDTO {

    private long totalProductos;
    private long productosStockBajo;

    private long ventasDelDia;
    private BigDecimal ingresosDelDia;

    private long ventasDelMes;
    private BigDecimal ingresosDelMes;
}
