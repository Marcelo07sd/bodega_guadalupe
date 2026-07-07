package com.negocio.controller;

import com.negocio.dto.*;
import com.negocio.reportes.ReportePdfGenerator;
import com.negocio.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Módulo exclusivo de Reportes. Acceso restringido a ADMINISTRADOR (ver SecurityConfig).
 * Todos los reportes aceptan un rango de fechas (?desde=yyyy-MM-dd&hasta=yyyy-MM-dd)
 * y pueden exportarse a PDF agregando el parámetro ?pdf=true.
 */
@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;
    private final ReportePdfGenerator pdfGenerator;

    // ---------------------------------------------------------------------
    // VENTAS DIARIAS / MENSUALES / ANUALES
    // ---------------------------------------------------------------------

    @GetMapping("/ventas-diarias")
    public ResponseEntity<?> ventasDiarias(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                            @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPeriodoDTO> datos = reporteService.ventasDiarias(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ventas diarias", List.of("Fecha", "N° Ventas", "Total (S/)"),
                datos.stream().map(d -> List.of(d.getPeriodo(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()))).toList(),
                "ventas-diarias.pdf");
    }

    @GetMapping("/ventas-mensuales")
    public ResponseEntity<?> ventasMensuales(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                              @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPeriodoDTO> datos = reporteService.ventasMensuales(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ventas mensuales", List.of("Mes", "N° Ventas", "Total (S/)"),
                datos.stream().map(d -> List.of(d.getPeriodo(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()))).toList(),
                "ventas-mensuales.pdf");
    }

    @GetMapping("/ventas-anuales")
    public ResponseEntity<?> ventasAnuales(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                            @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPeriodoDTO> datos = reporteService.ventasAnuales(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ventas anuales", List.of("Año", "N° Ventas", "Total (S/)"),
                datos.stream().map(d -> List.of(d.getPeriodo(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()))).toList(),
                "ventas-anuales.pdf");
    }

    // ---------------------------------------------------------------------
    // VENTAS POR VENDEDOR / CATEGORÍA / TIPO DE PAGO
    // ---------------------------------------------------------------------

    @GetMapping("/por-vendedor")
    public ResponseEntity<?> porVendedor(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                          @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPorVendedorDTO> datos = reporteService.ventasPorVendedor(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ventas por vendedor", List.of("Vendedor", "N° Ventas", "Total (S/)"),
                datos.stream().map(d -> List.of(d.getVendedor(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()))).toList(),
                "ventas-por-vendedor.pdf");
    }

    @GetMapping("/por-categoria")
    public ResponseEntity<?> porCategoria(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                           @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPorCategoriaDTO> datos = reporteService.ventasPorCategoria(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ventas por categoría", List.of("Categoría", "Unidades vendidas", "Total (S/)"),
                datos.stream().map(d -> List.of(d.getCategoria(), String.valueOf(d.getUnidadesVendidas()), formato(d.getTotal()))).toList(),
                "ventas-por-categoria.pdf");
    }

    @GetMapping("/tipo-pago")
    public ResponseEntity<?> porTipoPago(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                          @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPorTipoPagoDTO> datos = reporteService.ventasPorTipoPago(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ventas por tipo de pago", List.of("Método de pago", "N° Ventas", "Total (S/)", "% del total"),
                datos.stream().map(d -> List.of(d.getTipoPago(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()), d.getPorcentaje() + "%")).toList(),
                "ventas-por-tipo-pago.pdf");
    }

    // ---------------------------------------------------------------------
    // PRODUCTOS MÁS / MENOS VENDIDOS
    // ---------------------------------------------------------------------

    @GetMapping("/productos-mas-vendidos")
    public ResponseEntity<?> productosMasVendidos(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                                   @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                                   @RequestParam(defaultValue = "10") int limite,
                                                   @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteProductoVendidoDTO> datos = reporteService.productosMasVendidos(inicio(desde), fin(hasta), limite);
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Productos más vendidos", List.of("Producto", "Unidades vendidas", "Ingresos (S/)"),
                datos.stream().map(d -> List.of(d.getProducto(), String.valueOf(d.getUnidadesVendidas()), formato(d.getTotalIngresos()))).toList(),
                "productos-mas-vendidos.pdf");
    }

    @GetMapping("/productos-menos-vendidos")
    public ResponseEntity<?> productosMenosVendidos(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                                      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                                      @RequestParam(defaultValue = "10") int limite,
                                                      @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteProductoVendidoDTO> datos = reporteService.productosMenosVendidos(inicio(desde), fin(hasta), limite);
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Productos menos vendidos", List.of("Producto", "Unidades vendidas", "Ingresos (S/)"),
                datos.stream().map(d -> List.of(d.getProducto(), String.valueOf(d.getUnidadesVendidas()), formato(d.getTotalIngresos()))).toList(),
                "productos-menos-vendidos.pdf");
    }

    // ---------------------------------------------------------------------
    // STOCK
    // ---------------------------------------------------------------------

    @GetMapping("/productos-sin-stock")
    public ResponseEntity<?> productosSinStock(@RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteProductoStockDTO> datos = reporteService.productosSinStock();
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Productos sin stock", List.of("Producto", "Código de barras", "Stock"),
                datos.stream().map(d -> List.of(d.getProducto(), d.getCodigoBarras(), String.valueOf(d.getStock()))).toList(),
                "productos-sin-stock.pdf");
    }

    @GetMapping("/productos-stock-bajo")
    public ResponseEntity<?> productosStockBajo(@RequestParam(defaultValue = "5") int umbral,
                                                 @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteProductoStockDTO> datos = reporteService.productosStockBajo(umbral);
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Productos con stock bajo (umbral: " + umbral + ")", List.of("Producto", "Código de barras", "Stock"),
                datos.stream().map(d -> List.of(d.getProducto(), d.getCodigoBarras(), String.valueOf(d.getStock()))).toList(),
                "productos-stock-bajo.pdf");
    }

    // ---------------------------------------------------------------------
    // INGRESOS DIARIOS / MENSUALES
    // ---------------------------------------------------------------------

    @GetMapping("/ingresos-diarios")
    public ResponseEntity<?> ingresosDiarios(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                              @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                              @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPeriodoDTO> datos = reporteService.ingresosDiarios(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ingresos diarios", List.of("Fecha", "N° Ventas", "Ingresos (S/)"),
                datos.stream().map(d -> List.of(d.getPeriodo(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()))).toList(),
                "ingresos-diarios.pdf");
    }

    @GetMapping("/ingresos-mensuales")
    public ResponseEntity<?> ingresosMensuales(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                                                @RequestParam(defaultValue = "false") boolean pdf) {
        List<ReporteVentaPeriodoDTO> datos = reporteService.ingresosMensuales(inicio(desde), fin(hasta));
        if (!pdf) return ResponseEntity.ok(datos);

        return exportarPdf("Ingresos mensuales", List.of("Mes", "N° Ventas", "Ingresos (S/)"),
                datos.stream().map(d -> List.of(d.getPeriodo(), String.valueOf(d.getCantidadVentas()), formato(d.getTotal()))).toList(),
                "ingresos-mensuales.pdf");
    }

    // ---------------------------------------------------------------------
    // Nota: el "Historial de ventas" detallado (con productos por venta) ya
    // se expone, paginado, en GET /api/ventas?desde=&hasta=&pagina=&tamanio=
    // ---------------------------------------------------------------------

    // ---------------------------------------------------------------------
    // Utilidades internas
    // ---------------------------------------------------------------------

    private LocalDateTime inicio(LocalDate fecha) {
        return fecha.atStartOfDay();
    }

    private LocalDateTime fin(LocalDate fecha) {
        return fecha.atTime(LocalTime.MAX);
    }

    private String formato(BigDecimal valor) {
        return valor.setScale(2, java.math.RoundingMode.HALF_UP).toString();
    }

    private ResponseEntity<byte[]> exportarPdf(String titulo, List<String> encabezados, List<List<String>> filas, String nombreArchivo) {
        byte[] pdf = pdfGenerator.generar(titulo, encabezados, filas);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(nombreArchivo).build());

        return ResponseEntity.ok().headers(headers).body(pdf);
    }
}
