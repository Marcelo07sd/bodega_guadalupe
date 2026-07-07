package com.negocio.repository;

import com.negocio.entity.TipoPago;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Acceso a datos de la tabla tipos_pago. */
public interface TipoPagoRepository extends JpaRepository<TipoPago, Long> {

    Optional<TipoPago> findByNombreIgnoreCase(String nombre);
}
