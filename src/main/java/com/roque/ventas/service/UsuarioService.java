package com.roque.ventas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.roque.ventas.annotation.AuditarEliminacion;
import com.roque.ventas.entity.Usuario;
import com.roque.ventas.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    public Usuario crearUsuario(Usuario usuario) {
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    public Usuario obtenerPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
    }

    public List<Usuario> listar() {
        return usuarioRepository.findAll();
    }

    public Usuario desactivar(Long id) {
        Usuario usuario = obtenerPorId(id);
        usuario.setActivo(false);
        return usuarioRepository.save(usuario);
    }
    
    @AuditarEliminacion(entidad = "USUARIO", tipo = Usuario.class)
    public void eliminarVenta(Usuario usuario) {
    	usuarioRepository.delete(usuario);
    }

}
