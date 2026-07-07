package com.negocio.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entidad que representa los métodos de pago disponibles: Efectivo, Yape, Plin.
 * Tabla: tipos_pago
 */
@Entity
@Table(name = "tipos_pago")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TipoPago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre; // Efectivo | Yape | Plin
}
