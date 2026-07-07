package com.negocio.controller;

import com.negocio.dto.TipoPagoDTO;
import com.negocio.service.TipoPagoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoint de solo lectura para que el front pinte el combo de métodos de pago. */
@RestController
@RequestMapping("/api/tipos-pago")
@RequiredArgsConstructor
public class TipoPagoController {

    private final TipoPagoService tipoPagoService;

    @GetMapping
    public ResponseEntity<List<TipoPagoDTO>> listar() {
        return ResponseEntity.ok(tipoPagoService.listarTodos());
    }
}
