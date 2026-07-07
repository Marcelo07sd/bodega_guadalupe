package com.negocio.service;

import com.negocio.dto.UsuarioDTO;
import com.negocio.dto.UsuarioRequest;
import com.negocio.entity.Usuario;
import com.negocio.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de negocio para el CRUD de usuarios (administrador y vendedores).
 * Las contraseñas siempre se cifran con BCrypt antes de guardarse.
 */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(this::aDTO)
                .toList();
    }

    public UsuarioDTO obtenerPorId(Long id) {
        return aDTO(buscarOFallar(id));
    }

    public UsuarioDTO crear(UsuarioRequest request) {
        if (usuarioRepository.existsByUsuario(request.getUsuario())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese nombre de usuario");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria al crear un usuario");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .usuario(request.getUsuario())
                .password(passwordEncoder.encode(request.getPassword()))
                .rol(request.getRol())
                .activo(true)
                .build();

        return aDTO(usuarioRepository.save(usuario));
    }

    /** Si el password viene vacío, se conserva el actual (no se obliga a cambiarlo al editar). */
    public UsuarioDTO actualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscarOFallar(id);

        usuario.setNombre(request.getNombre());
        usuario.setUsuario(request.getUsuario());
        usuario.setRol(request.getRol());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return aDTO(usuarioRepository.save(usuario));
    }

    /** Borrado lógico: se desactiva en lugar de eliminar (mantiene el historial de ventas íntegro). */
    public void eliminar(Long id) {
        Usuario usuario = buscarOFallar(id);
        usuario.setActivo(false);
        usuarioRepository.save(usuario);
    }

    private Usuario buscarOFallar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con id: " + id));
    }

    private UsuarioDTO aDTO(Usuario usuario) {
        return UsuarioDTO.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .usuario(usuario.getUsuario())
                .rol(usuario.getRol())
                .activo(usuario.getActivo())
                .build();
    }
}
