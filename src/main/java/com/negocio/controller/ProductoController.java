package com.negocio.controller;

import com.negocio.dto.ProductoDTO;
import com.negocio.dto.ProductoRequest;
import com.negocio.service.ProductoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * CRUD de productos. Administrador y vendedores pueden listar/buscar
 * (necesario para el módulo de ventas); solo administrador crea, edita o elimina.
 */
@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<Page<ProductoDTO>> listar(
            @RequestParam(required = false) String buscar,
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String estadoStock,
            @RequestParam(required = false) String orden,
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(defaultValue = "10") int tamanio) {
        return ResponseEntity.ok(productoService.listar(buscar, categoriaId, estadoStock, orden, pagina, tamanio));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    // Usado por el módulo de ventas al leer el código de barras con la lectora USB
    @GetMapping("/codigo-barras/{codigo}")
    public ResponseEntity<ProductoDTO> buscarPorCodigo(@PathVariable String codigo) {
        return ResponseEntity.ok(productoService.buscarPorCodigoBarras(codigo));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<ProductoDTO> crear(@Valid @RequestPart("producto") ProductoRequest request,
                                              @RequestPart(value = "imagen", required = false) MultipartFile imagen) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request, imagen));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public ResponseEntity<ProductoDTO> actualizar(@PathVariable Long id,
                                                   @Valid @RequestPart("producto") ProductoRequest request,
                                                   @RequestPart(value = "imagen", required = false) MultipartFile imagen) {
        return ResponseEntity.ok(productoService.actualizar(id, request, imagen));
    }

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
