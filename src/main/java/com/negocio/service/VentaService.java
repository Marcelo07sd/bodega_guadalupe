package com.negocio.service;

import com.negocio.dto.*;
import com.negocio.entity.*;
import com.negocio.repository.ProductoRepository;
import com.negocio.repository.TipoPagoRepository;
import com.negocio.repository.UsuarioRepository;
import com.negocio.repository.VentaRepository;
import com.negocio.util.HorarioPeru;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Lógica de negocio del módulo de Ventas.
 * Responsable de: validar stock disponible, calcular subtotales y total,
 * descontar automáticamente el inventario y persistir la venta con su detalle
 * en una única transacción (todo o nada).
 *
 * La clase es @Transactional(readOnly = true) por defecto porque VentaDTO
 * navega relaciones LAZY (vendedor, tipoPago, detalles.producto). El método
 * registrar() sobreescribe esto con @Transactional (lectura-escritura).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TipoPagoRepository tipoPagoRepository;

    /**
     * Registra una venta completa: por cada ítem valida stock, descuenta inventario
     * y arma el detalle. Si cualquier producto no tiene stock suficiente, se lanza
     * una excepción y la transacción completa se revierte (no se descuenta nada).
     */
    @Transactional
    public VentaDTO registrar(VentaRequest request, Authentication authentication) {
        Usuario vendedor = obtenerUsuarioAutenticado(authentication);

        TipoPago tipoPago = tipoPagoRepository.findById(request.getTipoPagoId())
                .orElseThrow(() -> new EntityNotFoundException("Tipo de pago no encontrado"));

        Venta venta = Venta.builder()
                .fechaHora(HorarioPeru.ahora())
                .vendedor(vendedor)
                .tipoPago(tipoPago)
                .total(BigDecimal.ZERO)
                .build();

        BigDecimal totalVenta = BigDecimal.ZERO;

        for (ItemVentaRequest item : request.getItems()) {
            Producto producto = productoRepository.findById(item.getProductoId())
                    .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado: id " + item.getProductoId()));

            if (producto.getStock() < item.getCantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para \"" + producto.getNombre() + "\". Disponible: " + producto.getStock());
            }

            // Descuento automático del inventario
            producto.setStock(producto.getStock() - item.getCantidad());
            productoRepository.save(producto);

            BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(item.getCantidad()));

            DetalleVenta detalle = DetalleVenta.builder()
                    .producto(producto)
                    .cantidad(item.getCantidad())
                    .precio(producto.getPrecio())
                    .subtotal(subtotal)
                    .build();

            venta.agregarDetalle(detalle);
            totalVenta = totalVenta.add(subtotal);
        }

        venta.setTotal(totalVenta);

        Venta guardada = ventaRepository.save(venta);
        return aDTO(guardada);
    }

    public VentaDTO obtenerPorId(Long id) {
        Venta venta = ventaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Venta no encontrada con id: " + id));
        return aDTO(venta);
    }

    /** Historial de ventas paginado, filtrado por rango de fechas. */
    public Page<VentaDTO> listarPorRango(LocalDateTime desde, LocalDateTime hasta, int pagina, int tamanio) {
        Pageable pageable = PageRequest.of(pagina, tamanio);
        return ventaRepository.findByFechaHoraBetweenOrderByFechaHoraDesc(desde, hasta, pageable)
                .map(this::aDTO);
    }

    private Usuario obtenerUsuarioAutenticado(Authentication authentication) {
        String usuarioLogueado = authentication.getName();
        return usuarioRepository.findByUsuario(usuarioLogueado)
                .orElseThrow(() -> new EntityNotFoundException("Usuario autenticado no encontrado"));
    }

    private VentaDTO aDTO(Venta venta) {
        return VentaDTO.builder()
                .id(venta.getId())
                .fechaHora(venta.getFechaHora())
                .vendedorId(venta.getVendedor().getId())
                .vendedorNombre(venta.getVendedor().getNombre())
                .tipoPagoId(venta.getTipoPago().getId())
                .tipoPagoNombre(venta.getTipoPago().getNombre())
                .total(venta.getTotal())
                .detalles(venta.getDetalles().stream().map(this::detalleADTO).toList())
                .build();
    }

    private DetalleVentaDTO detalleADTO(DetalleVenta detalle) {
        return DetalleVentaDTO.builder()
                .productoId(detalle.getProducto().getId())
                .productoNombre(detalle.getProducto().getNombre())
                .productoImagenUrl(detalle.getProducto().getImagenUrl())
                .cantidad(detalle.getCantidad())
                .precio(detalle.getPrecio())
                .subtotal(detalle.getSubtotal())
                .build();
    }
}
