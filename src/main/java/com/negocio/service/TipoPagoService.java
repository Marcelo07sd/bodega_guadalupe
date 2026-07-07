package com.negocio.service;

import com.negocio.dto.TipoPagoDTO;
import com.negocio.repository.TipoPagoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Lectura de los métodos de pago disponibles (Efectivo, Yape, Plin). Se siembran con data.sql. */
@Service
@RequiredArgsConstructor
public class TipoPagoService {

    private final TipoPagoRepository tipoPagoRepository;

    public List<TipoPagoDTO> listarTodos() {
        return tipoPagoRepository.findAll()
                .stream()
                .map(tp -> new TipoPagoDTO(tp.getId(), tp.getNombre()))
                .toList();
    }
}
