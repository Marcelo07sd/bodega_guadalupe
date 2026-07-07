package com.negocio.repository;

import com.negocio.entity.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/** Acceso a datos de la tabla productos. */
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigoBarrasAndActivoTrue(String codigoBarras);

    boolean existsByCodigoBarras(String codigoBarras);

    Page<Producto> findByActivoTrue(Pageable pageable);

    long countByActivoTrue();

    long countByActivoTrueAndStockLessThanEqual(Integer stockMinimo);

    // Usado por el módulo de Categorías para mostrar "N° de productos" por categoría
    long countByCategoria_IdAndActivoTrue(Long categoriaId);

    /**
     * Búsqueda combinada para el listado de productos: texto (nombre o código de
     * barras), categoría y rango de stock son todos opcionales (si el parámetro
     * llega null, esa condición se ignora). El orden lo aplica Spring Data a
     * partir del Sort incluido en el Pageable, así que no hace falta duplicar
     * lógica de ordenamiento aquí.
     */
    @Query("SELECT p FROM Producto p WHERE p.activo = true " +
           "AND (:texto IS NULL OR LOWER(p.nombre) LIKE LOWER(CONCAT('%', :texto, '%')) " +
           "     OR LOWER(p.codigoBarras) LIKE LOWER(CONCAT('%', :texto, '%'))) " +
           "AND (:categoriaId IS NULL OR p.categoria.id = :categoriaId) " +
           "AND (:stockMin IS NULL OR p.stock >= :stockMin) " +
           "AND (:stockMax IS NULL OR p.stock <= :stockMax)")
    Page<Producto> buscarConFiltros(@Param("texto") String texto,
                                     @Param("categoriaId") Long categoriaId,
                                     @Param("stockMin") Integer stockMin,
                                     @Param("stockMax") Integer stockMax,
                                     Pageable pageable);
}
