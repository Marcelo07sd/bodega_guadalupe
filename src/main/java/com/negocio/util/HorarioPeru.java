package com.negocio.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Punto único para obtener la fecha/hora actual del sistema.
 *
 * IMPORTANTE: el negocio opera en Perú, así que todas las fechas de venta,
 * reportes y comprobantes deben registrarse siempre en horario de Lima
 * (America/Lima, UTC-5), sin importar en qué país esté alojado físicamente
 * el servidor donde corra el backend (por ejemplo, si en producción se
 * despliega en un servidor en EE.UU. o Europa).
 *
 * Usar LocalDateTime.now() o LocalDate.now() directamente es un error común:
 * esos métodos toman la zona horaria por defecto del sistema operativo del
 * servidor, que puede no coincidir con Perú. Todo el código de negocio debe
 * usar esta clase en su lugar.
 */
public final class HorarioPeru {

    public static final ZoneId ZONA = ZoneId.of("America/Lima");

    private HorarioPeru() {
        // Clase de utilidades: no se instancia
    }

    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA);
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }
}
