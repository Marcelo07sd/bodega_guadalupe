package com.negocio.service;

import com.negocio.dto.ProductoDTO;
import com.negocio.dto.ProductoRequest;
import com.negocio.entity.Categoria;
import com.negocio.entity.Producto;
import com.negocio.repository.CategoriaRepository;
import com.negocio.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lógica de negocio para el módulo de productos: CRUD, búsqueda paginada,
 * subida de imagen a Cloudinary y consulta por código de barras (lectora USB).
 *
 * IMPORTANTE: la clase es @Transactional(readOnly = true) porque Producto
 * tiene una relación LAZY hacia Categoria. Con spring.jpa.open-in-view=false,
 * si no hay una transacción abierta mientras se arma el DTO (aDTO), acceder a
 * producto.getCategoria().getNombre() lanza LazyInitializationException y
 * el endpoint responde 500. Los métodos que escriben se marcan aparte como
 * de lectura-escritura.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final CloudinaryService cloudinaryService;

    /**
     * Listado paginado con buscador, filtro por categoría, filtro por estado de
     * stock y orden, todos opcionales.
     *
     * @param texto        texto a buscar en nombre o código de barras (null = sin filtro)
     * @param categoriaId  id de categoría a filtrar (null = todas las categorías)
     * @param estadoStock  "con_stock" | "stock_bajo" | "sin_stock" | null (todos)
     * @param orden        "nombre_asc" | "nombre_desc" | "precio_asc" | "precio_desc" |
     *                     "stock_asc" | "stock_desc" (default: nombre_asc)
     */
    public Page<ProductoDTO> listar(String texto, Long categoriaId, String estadoStock,
                                     String orden, int pagina, int tamanio) {

        Pageable pageable = PageRequest.of(pagina, tamanio, resolverOrden(orden));

        String textoFiltro = (texto == null || texto.isBlank()) ? null : texto.trim();

        Integer[] rangoStock = resolverRangoStock(estadoStock);

        Page<Producto> productos = productoRepository.buscarConFiltros(
                textoFiltro, categoriaId, rangoStock[0], rangoStock[1], pageable);

        return productos.map(this::aDTO);
    }

    /** Traduce el parámetro "orden" recibido del frontend a un Sort de Spring Data. */
    private Sort resolverOrden(String orden) {
        if (orden == null || orden.isBlank()) {
            return Sort.by(Sort.Direction.ASC, "nombre");
        }
        return switch (orden) {
            case "nombre_desc" -> Sort.by(Sort.Direction.DESC, "nombre");
            case "precio_asc" -> Sort.by(Sort.Direction.ASC, "precio");
            case "precio_desc" -> Sort.by(Sort.Direction.DESC, "precio");
            case "stock_asc" -> Sort.by(Sort.Direction.ASC, "stock");
            case "stock_desc" -> Sort.by(Sort.Direction.DESC, "stock");
            default -> Sort.by(Sort.Direction.ASC, "nombre");
        };
    }

    /** Traduce el estado de stock elegido a un rango [min, max] para la consulta (null = sin límite). */
    private Integer[] resolverRangoStock(String estadoStock) {
        if (estadoStock == null || estadoStock.isBlank() || estadoStock.equals("todos")) {
            return new Integer[]{null, null};
        }
        return switch (estadoStock) {
            case "sin_stock" -> new Integer[]{0, 0};
            case "stock_bajo" -> new Integer[]{1, 5};
            case "con_stock" -> new Integer[]{6, null};
            default -> new Integer[]{null, null};
        };
    }

    public ProductoDTO obtenerPorId(Long id) {
        return aDTO(buscarOFallar(id));
    }

    /** Usado por el módulo de ventas al escanear el código de barras. */
    public ProductoDTO buscarPorCodigoBarras(String codigoBarras) {
        Producto producto = productoRepository.findByCodigoBarrasAndActivoTrue(codigoBarras)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado para el código: " + codigoBarras));
        return aDTO(producto);
    }

    @Transactional
    public ProductoDTO crear(ProductoRequest request, MultipartFile imagen) {
        if (productoRepository.existsByCodigoBarras(request.getCodigoBarras())) {
            throw new IllegalArgumentException("Ya existe un producto con ese código de barras");
        }

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        String urlImagen = (imagen != null && !imagen.isEmpty())
                ? cloudinaryService.subirImagen(imagen)
                : null;

        Producto producto = Producto.builder()
                .codigoBarras(request.getCodigoBarras())
                .nombre(request.getNombre())
                .descripcion(request.getDescripcion())
                .precio(request.getPrecio())
                .stock(request.getStock())
                .imagenUrl(urlImagen)
                .categoria(categoria)
                .activo(true)
                .build();

        return aDTO(productoRepository.save(producto));
    }

    @Transactional
    public ProductoDTO actualizar(Long id, ProductoRequest request, MultipartFile imagen) {
        Producto producto = buscarOFallar(id);

        Categoria categoria = categoriaRepository.findById(request.getCategoriaId())
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada"));

        producto.setCodigoBarras(request.getCodigoBarras());
        producto.setNombre(request.getNombre());
        producto.setDescripcion(request.getDescripcion());
        producto.setPrecio(request.getPrecio());
        producto.setStock(request.getStock());
        producto.setCategoria(categoria);

        if (imagen != null && !imagen.isEmpty()) {
            producto.setImagenUrl(cloudinaryService.subirImagen(imagen));
        }

        return aDTO(productoRepository.save(producto));
    }

    /** Borrado lógico: se marca como inactivo en lugar de eliminar físicamente. */
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarOFallar(id);
        producto.setActivo(false);
        productoRepository.save(producto);
    }

    private Producto buscarOFallar(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto no encontrado con id: " + id));
    }

    private ProductoDTO aDTO(Producto producto) {
        return ProductoDTO.builder()
                .id(producto.getId())
                .codigoBarras(producto.getCodigoBarras())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .precio(producto.getPrecio())
                .stock(producto.getStock())
                .imagenUrl(producto.getImagenUrl())
                .categoriaId(producto.getCategoria().getId())
                .categoriaNombre(producto.getCategoria().getNombre())
                .build();
    }
}
