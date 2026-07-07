package com.negocio.service;

import com.negocio.dto.*;
import com.negocio.entity.DetalleVenta;
import com.negocio.entity.Venta;
import com.negocio.repository.DetalleVentaRepository;
import com.negocio.repository.ProductoRepository;
import com.negocio.repository.VentaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Servicio que centraliza el cálculo de todos los reportes estadísticos del sistema.
 * El volumen de datos de una tienda de abarrotes es manejable en memoria, por lo que
 * se obtienen las ventas/detalles del rango y se agrupan con streams de Java
 * (más simple y legible que JPQL con GROUP BY anidados).
 *
 * IMPORTANTE: @Transactional(readOnly = true) es obligatorio aquí porque se
 * navegan relaciones LAZY (venta.getVendedor(), venta.getTipoPago(),
 * detalle.getProducto().getCategoria()) mientras se arman los DTO. Sin la
 * transacción abierta (y con spring.jpa.open-in-view=false), esto lanza
 * LazyInitializationException y el endpoint responde 500.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService {

    private final VentaRepository ventaRepository;
    private final DetalleVentaRepository detalleVentaRepository;
    private final ProductoRepository productoRepository;

    private static final DateTimeFormatter FORMATO_DIA = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter FORMATO_MES = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter FORMATO_ANIO = DateTimeFormatter.ofPattern("yyyy");

    // ===================== VENTAS POR PERIODO (diarias / mensuales / anuales) =====================

    public List<ReporteVentaPeriodoDTO> ventasDiarias(LocalDateTime desde, LocalDateTime hasta) {
        return agruparPorPeriodo(desde, hasta, FORMATO_DIA);
    }

    public List<ReporteVentaPeriodoDTO> ventasMensuales(LocalDateTime desde, LocalDateTime hasta) {
        return agruparPorPeriodo(desde, hasta, FORMATO_MES);
    }

    public List<ReporteVentaPeriodoDTO> ventasAnuales(LocalDateTime desde, LocalDateTime hasta) {
        return agruparPorPeriodo(desde, hasta, FORMATO_ANIO);
    }

    // Los reportes de "ingresos" usan exactamente la misma agrupación que "ventas por periodo"
    public List<ReporteVentaPeriodoDTO> ingresosDiarios(LocalDateTime desde, LocalDateTime hasta) {
        return ventasDiarias(desde, hasta);
    }

    public List<ReporteVentaPeriodoDTO> ingresosMensuales(LocalDateTime desde, LocalDateTime hasta) {
        return ventasMensuales(desde, hasta);
    }

    private List<ReporteVentaPeriodoDTO> agruparPorPeriodo(LocalDateTime desde, LocalDateTime hasta, DateTimeFormatter formato) {
        List<Venta> ventas = ventaRepository.findByFechaHoraBetween(desde, hasta);

        Map<String, List<Venta>> agrupadas = ventas.stream()
                .collect(Collectors.groupingBy(v -> v.getFechaHora().format(formato)));

        return agrupadas.entrySet().stream()
                .map(e -> new ReporteVentaPeriodoDTO(
                        e.getKey(),
                        e.getValue().size(),
                        sumarTotales(e.getValue())))
                .sorted(Comparator.comparing(ReporteVentaPeriodoDTO::getPeriodo))
                .toList();
    }

    // ===================== VENTAS POR VENDEDOR =====================

    public List<ReporteVentaPorVendedorDTO> ventasPorVendedor(LocalDateTime desde, LocalDateTime hasta) {
        List<Venta> ventas = ventaRepository.findByFechaHoraBetween(desde, hasta);

        Map<String, List<Venta>> agrupadas = ventas.stream()
                .collect(Collectors.groupingBy(v -> v.getVendedor().getNombre()));

        return agrupadas.entrySet().stream()
                .map(e -> new ReporteVentaPorVendedorDTO(e.getKey(), e.getValue().size(), sumarTotales(e.getValue())))
                .sorted(Comparator.comparing(ReporteVentaPorVendedorDTO::getTotal).reversed())
                .toList();
    }

    // ===================== VENTAS POR CATEGORÍA =====================

    public List<ReporteVentaPorCategoriaDTO> ventasPorCategoria(LocalDateTime desde, LocalDateTime hasta) {
        List<DetalleVenta> detalles = detalleVentaRepository.findByVentaFechaHoraBetween(desde, hasta);

        Map<String, List<DetalleVenta>> agrupados = detalles.stream()
                .collect(Collectors.groupingBy(d -> d.getProducto().getCategoria().getNombre()));

        return agrupados.entrySet().stream()
                .map(e -> new ReporteVentaPorCategoriaDTO(
                        e.getKey(),
                        e.getValue().stream().mapToLong(DetalleVenta::getCantidad).sum(),
                        sumarSubtotales(e.getValue())))
                .sorted(Comparator.comparing(ReporteVentaPorCategoriaDTO::getTotal).reversed())
                .toList();
    }

    // ===================== VENTAS POR TIPO DE PAGO =====================

    public List<ReporteVentaPorTipoPagoDTO> ventasPorTipoPago(LocalDateTime desde, LocalDateTime hasta) {
        List<Venta> ventas = ventaRepository.findByFechaHoraBetween(desde, hasta);
        BigDecimal totalGeneral = sumarTotales(ventas);

        Map<String, List<Venta>> agrupadas = ventas.stream()
                .collect(Collectors.groupingBy(v -> v.getTipoPago().getNombre()));

        return agrupadas.entrySet().stream()
                .map(e -> {
                    BigDecimal totalGrupo = sumarTotales(e.getValue());
                    double porcentaje = totalGeneral.compareTo(BigDecimal.ZERO) == 0
                            ? 0.0
                            : totalGrupo.multiply(BigDecimal.valueOf(100))
                                .divide(totalGeneral, 2, RoundingMode.HALF_UP)
                                .doubleValue();
                    return new ReporteVentaPorTipoPagoDTO(e.getKey(), e.getValue().size(), totalGrupo, porcentaje);
                })
                .sorted(Comparator.comparing(ReporteVentaPorTipoPagoDTO::getTotal).reversed())
                .toList();
    }

    // ===================== PRODUCTOS MÁS / MENOS VENDIDOS =====================

    public List<ReporteProductoVendidoDTO> productosMasVendidos(LocalDateTime desde, LocalDateTime hasta, int limite) {
        return productosOrdenadosPorVentas(desde, hasta, true, limite);
    }

    public List<ReporteProductoVendidoDTO> productosMenosVendidos(LocalDateTime desde, LocalDateTime hasta, int limite) {
        return productosOrdenadosPorVentas(desde, hasta, false, limite);
    }

    private List<ReporteProductoVendidoDTO> productosOrdenadosPorVentas(LocalDateTime desde, LocalDateTime hasta,
                                                                          boolean descendente, int limite) {
        List<DetalleVenta> detalles = detalleVentaRepository.findByVentaFechaHoraBetween(desde, hasta);

        Map<String, List<DetalleVenta>> agrupados = detalles.stream()
                .collect(Collectors.groupingBy(d -> d.getProducto().getNombre()));

        Comparator<ReporteProductoVendidoDTO> comparador = Comparator.comparing(ReporteProductoVendidoDTO::getUnidadesVendidas);
        if (descendente) comparador = comparador.reversed();

        return agrupados.entrySet().stream()
                .map(e -> new ReporteProductoVendidoDTO(
                        e.getKey(),
                        e.getValue().stream().mapToLong(DetalleVenta::getCantidad).sum(),
                        sumarSubtotales(e.getValue())))
                .sorted(comparador)
                .limit(limite)
                .toList();
    }

    // ===================== PRODUCTOS SIN STOCK / STOCK BAJO =====================

    public List<ReporteProductoStockDTO> productosSinStock() {
        return productoRepository.findByActivoTrue(org.springframework.data.domain.Pageable.unpaged())
                .stream()
                .filter(p -> p.getStock() == 0)
                .map(p -> new ReporteProductoStockDTO(p.getNombre(), p.getCodigoBarras(), p.getStock()))
                .toList();
    }

    public List<ReporteProductoStockDTO> productosStockBajo(int umbral) {
        return productoRepository.findByActivoTrue(org.springframework.data.domain.Pageable.unpaged())
                .stream()
                .filter(p -> p.getStock() > 0 && p.getStock() <= umbral)
                .map(p -> new ReporteProductoStockDTO(p.getNombre(), p.getCodigoBarras(), p.getStock()))
                .sorted(Comparator.comparingInt(ReporteProductoStockDTO::getStock))
                .toList();
    }

    // ===================== HISTORIAL DE VENTAS =====================
    // El historial paginado ya se expone en GET /api/ventas?desde=&hasta=, se reutiliza desde ahí.

    // ===================== Utilidades internas =====================

    private BigDecimal sumarTotales(List<Venta> ventas) {
        return ventas.stream().map(Venta::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumarSubtotales(List<DetalleVenta> detalles) {
        return detalles.stream().map(DetalleVenta::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
