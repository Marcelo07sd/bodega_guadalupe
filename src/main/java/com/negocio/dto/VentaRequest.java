package com.negocio.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * DTO de entrada para registrar una venta.
 * El vendedor se obtiene del usuario autenticado (token JWT), no se envía desde el front.
 */
@Data
public class VentaRequest {

    @NotNull(message = "El tipo de pago es obligatorio")
    private Long tipoPagoId;

    @NotEmpty(message = "La venta debe tener al menos un producto")
    @Valid
    private List<ItemVentaRequest> items;
}
