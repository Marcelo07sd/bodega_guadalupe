package com.negocio.controller;

import com.negocio.dto.VentaDTO;
import com.negocio.dto.VentaRequest;
import com.negocio.reportes.ComprobantePdfGenerator;
import com.negocio.service.VentaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Endpoints del módulo de ventas. Disponible para ADMINISTRADOR y VENDEDOR
 * (ambos autenticados pueden vender; la regla está en SecurityConfig: cualquier
 * autenticado, ya que esta ruta no aparece restringida a un rol específico).
 */
@RestController
@RequestMapping("/api/ventas")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;
    private final ComprobantePdfGenerator comprobantePdfGenerator;

    @PostMapping
    public ResponseEntity<VentaDTO> registrar(@Valid @RequestBody VentaRequest request, Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ventaService.registrar(request, authentication));
    }

    // Genera y descarga el comprobante en PDF de una venta ya registrada.
    // El frontend llama a este endpoint inmediatamente después de POST /api/ventas.
    @GetMapping("/{id}/comprobante")
    public ResponseEntity<byte[]> descargarComprobante(@PathVariable Long id) {
        VentaDTO venta = ventaService.obtenerPorId(id);
        byte[] pdf = comprobantePdfGenerator.generar(venta);

        String nombreArchivo = "comprobante-" + String.format("%06d", id) + ".pdf";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment().filename(nombreArchivo).build());

        return ResponseEntity.ok().headers(headers).body(pdf);
    }

    @GetMapping("/{id}")
    public ResponseEntity<VentaDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(ventaService.obtenerPorId(id));
    }

    // Historial de ventas filtrado por rango de fechas (yyyy-MM-dd), usado también por Reportes
    @GetMapping
    public ResponseEntity<Page<VentaDTO>> listar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanio) {

        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.atTime(LocalTime.MAX);

        return ResponseEntity.ok(ventaService.listarPorRango(inicio, fin, pagina, tamanio));
    }
}
