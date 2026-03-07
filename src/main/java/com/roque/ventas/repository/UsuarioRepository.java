package com.roque.ventas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roque.ventas.entity.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

}
