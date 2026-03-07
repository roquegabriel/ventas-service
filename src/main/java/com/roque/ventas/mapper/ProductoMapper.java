package com.roque.ventas.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.roque.ventas.dto.request.ProductoRequestDTO;
import com.roque.ventas.dto.response.ProductoResponseDTO;
import com.roque.ventas.entity.Producto;

@Mapper(componentModel = "spring")
public interface ProductoMapper {

	Producto toEntity(ProductoRequestDTO dto);

	ProductoResponseDTO toResponse(Producto entity);

	List<ProductoResponseDTO> toResponseList(List<Producto> entities);
}
