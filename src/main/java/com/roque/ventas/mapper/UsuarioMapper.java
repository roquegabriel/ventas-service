package com.roque.ventas.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.roque.ventas.dto.UsuarioRequestDTO;
import com.roque.ventas.dto.UsuarioResponseDTO;
import com.roque.ventas.entity.Usuario;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    Usuario toEntity(UsuarioRequestDTO dto);

    UsuarioResponseDTO toResponse(Usuario entity);

    List<UsuarioResponseDTO> toResponseList(List<Usuario> entities);
}

