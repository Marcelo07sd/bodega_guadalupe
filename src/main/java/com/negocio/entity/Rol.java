package com.negocio.entity;

/**
 * Roles disponibles dentro del sistema.
 * ADMINISTRADOR: acceso total (productos, categorías, usuarios, ventas, reportes, dashboard).
 * VENDEDOR: acceso limitado al módulo de ventas y consulta de productos.
 */
public enum Rol {
    ADMINISTRADOR,
    VENDEDOR
}
