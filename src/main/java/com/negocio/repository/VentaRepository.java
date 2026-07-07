package com.negocio.repository;

import com.negocio.entity.Venta;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Acceso a datos de la tabla ventas. Incluye consultas usadas por dashboard y reportes. */
public interface VentaRepository extends JpaRepository<Venta, Long> {

    Page<Venta> findByFechaHoraBetweenOrderByFechaHoraDesc(LocalDateTime desde, LocalDateTime hasta, Pageable pageable);

    List<Venta> findByFechaHoraBetween(LocalDateTime desde, LocalDateTime hasta);

    @Query("SELECT COALESCE(SUM(v.total), 0) FROM Venta v WHERE v.fechaHora BETWEEN :desde AND :hasta")
    BigDecimal sumarTotalEntreFechas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    @Query("SELECT COUNT(v) FROM Venta v WHERE v.fechaHora BETWEEN :desde AND :hasta")
    long contarEntreFechas(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);

    List<Venta> findByVendedor_IdAndFechaHoraBetween(Long vendedorId, LocalDateTime desde, LocalDateTime hasta);
}
