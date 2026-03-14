package com.roque.ventas.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.roque.ventas.dto.request.VentaRequestDTO;
import com.roque.ventas.dto.response.VentaResponseDTO;
import com.roque.ventas.entity.Venta;

@Mapper(componentModel = "spring", uses = {
        ClienteMapper.class,
        UsuarioMapper.class,
        DetalleVentaMapper.class
})
public interface VentaMapper {

    VentaResponseDTO toResponse(Venta entity);

    List<VentaResponseDTO> toResponseList(List<Venta> entities);

}

