package com.roque.ventas.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.roque.ventas.dto.response.DetalleVentaResponseDTO;
import com.roque.ventas.entity.DetalleVenta;

@Mapper(componentModel = "spring")
public interface DetalleVentaMapper {

    @Mapping(source = "producto.id", target = "productoId")
    @Mapping(source = "producto.nombre", target = "productoNombre")
    DetalleVentaResponseDTO toResponse(DetalleVenta entity);

}
