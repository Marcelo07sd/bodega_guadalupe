package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Fila del reporte de productos sin stock o con stock bajo. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReporteProductoStockDTO {
    private String producto;
    private String codigoBarras;
    private int stock;
}
