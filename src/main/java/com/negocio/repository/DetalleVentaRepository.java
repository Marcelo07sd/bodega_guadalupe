package com.negocio.repository;

import com.negocio.entity.DetalleVenta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/** Acceso a datos de la tabla detalle_ventas. Soporta los reportes de productos más/menos vendidos. */
public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Long> {

    @Query("SELECT dv FROM DetalleVenta dv WHERE dv.venta.fechaHora BETWEEN :desde AND :hasta")
    List<DetalleVenta> findByVentaFechaHoraBetween(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}
