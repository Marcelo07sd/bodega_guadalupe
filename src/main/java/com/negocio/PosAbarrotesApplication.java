package com.negocio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

/**
 * Clase principal del Sistema Web de Punto de Venta (POS) para Tienda de Abarrotes.
 * Punto de entrada de la aplicación Spring Boot.
 */
@SpringBootApplication
public class PosAbarrotesApplication {

    public static void main(String[] args) {
        // El negocio opera en Perú. Se fija la zona horaria por defecto de TODA
        // la JVM a Lima ni bien arranca la aplicación, para que sin importar en
        // qué país esté alojado físicamente el servidor en producción, cualquier
        // fecha/hora que maneje el backend sea consistente con horario peruano.
        // Es una capa de defensa adicional a HorarioPeru.java (la fuente
        // principal de verdad usada explícitamente en el código de negocio).
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));

        SpringApplication.run(PosAbarrotesApplication.class, args);
    }
}
