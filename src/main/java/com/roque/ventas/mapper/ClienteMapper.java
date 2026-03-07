package com.roque.ventas.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.roque.ventas.dto.request.ClienteRequestDTO;
import com.roque.ventas.dto.response.ClienteResponseDTO;
import com.roque.ventas.entity.Cliente;

@Mapper(componentModel = "spring")
public interface ClienteMapper {

    Cliente toEntity(ClienteRequestDTO dto);

    ClienteResponseDTO toResponse(Cliente entity);

    List<ClienteResponseDTO> toResponseList(List<Cliente> entities);
}
