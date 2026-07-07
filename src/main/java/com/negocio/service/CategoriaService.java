package com.negocio.service;

import com.negocio.dto.CategoriaDTO;
import com.negocio.entity.Categoria;
import com.negocio.repository.CategoriaRepository;
import com.negocio.repository.ProductoRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de negocio para el CRUD de categorías.
 * No se utiliza el patrón ServiceImpl: la implementación va directamente aquí.
 */
@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public List<CategoriaDTO> listarTodas() {
        return categoriaRepository.findAll()
                .stream()
                .map(this::aDTO)
                .toList();
    }

    public CategoriaDTO obtenerPorId(Long id) {
        Categoria categoria = buscarOFallar(id);
        return aDTO(categoria);
    }

    public CategoriaDTO crear(CategoriaDTO dto) {
        if (categoriaRepository.existsByNombreIgnoreCase(dto.getNombre())) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre");
        }

        Categoria categoria = Categoria.builder()
                .nombre(dto.getNombre())
                .descripcion(dto.getDescripcion())
                .build();

        return aDTO(categoriaRepository.save(categoria));
    }

    public CategoriaDTO actualizar(Long id, CategoriaDTO dto) {
        Categoria categoria = buscarOFallar(id);
        categoria.setNombre(dto.getNombre());
        categoria.setDescripcion(dto.getDescripcion());
        return aDTO(categoriaRepository.save(categoria));
    }

    public void eliminar(Long id) {
        Categoria categoria = buscarOFallar(id);
        categoriaRepository.delete(categoria);
    }

    private Categoria buscarOFallar(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Categoría no encontrada con id: " + id));
    }

    private CategoriaDTO aDTO(Categoria categoria) {
        long cantidadProductos = productoRepository.countByCategoria_IdAndActivoTrue(categoria.getId());
        return new CategoriaDTO(categoria.getId(), categoria.getNombre(), categoria.getDescripcion(), cantidadProductos);
    }
}
