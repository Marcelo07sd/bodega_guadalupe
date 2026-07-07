package com.negocio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** DTO de salida de una venta, con el detalle de productos incluido. */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VentaDTO {

    private Long id;
    private LocalDateTime fechaHora;
    private Long vendedorId;
    private String vendedorNombre;
    private Long tipoPagoId;
    private String tipoPagoNombre;
    private BigDecimal total;
    private List<DetalleVentaDTO> detalles;
}
