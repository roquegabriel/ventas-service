package com.roque.ventas.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.roque.ventas.dto.request.UsuarioRequestDTO;
import com.roque.ventas.dto.response.UsuarioResponseDTO;
import com.roque.ventas.entity.Usuario;
import com.roque.ventas.mapper.UsuarioMapper;
import com.roque.ventas.service.UsuarioService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final UsuarioMapper usuarioMapper;

    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> crear(@Valid @RequestBody UsuarioRequestDTO dto) {
        Usuario usuario = usuarioMapper.toEntity(dto);
        Usuario creado = usuarioService.crearUsuario(usuario);
        return ResponseEntity.ok(usuarioMapper.toResponse(creado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(
                usuarioMapper.toResponse(usuarioService.obtenerPorId(id))
        );
    }

    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> listar() {
        return ResponseEntity.ok(
                usuarioMapper.toResponseList(usuarioService.listar())
        );
    }

    @PutMapping("/{id}/desactivar")
    public ResponseEntity<UsuarioResponseDTO> desactivar(@PathVariable Long id) {
        Usuario usuario = usuarioService.desactivar(id);
        return ResponseEntity.ok(usuarioMapper.toResponse(usuario));
    }
}
