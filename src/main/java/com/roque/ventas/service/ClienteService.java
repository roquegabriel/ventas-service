package com.roque.ventas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.annotation.AuditarConsulta;
import com.roque.ventas.annotation.AuditarEliminacion;
import com.roque.ventas.entity.Cliente;
import com.roque.ventas.repository.ClienteRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public Cliente crearCliente(Cliente cliente) {
        return clienteRepository.save(cliente);
    }

    @AuditarConsulta(entidad = "CLIENTE", descripcion = "Consulta de datos personales")
    public Cliente obtenerPorId(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cliente no encontrado"));
    }

    public List<Cliente> listar() {
        return clienteRepository.findAll();
    }

    @AuditarCambio(entidad = "CLIENTE")
    public Cliente actualizar(Long id, Cliente datos) {
        Cliente cliente = obtenerPorId(id);
        cliente.setNombre(datos.getNombre());
        cliente.setApellido(datos.getApellido());
        cliente.setEmail(datos.getEmail());
        cliente.setTelefono(datos.getTelefono());
        cliente.setDireccion(datos.getDireccion());
        return clienteRepository.save(cliente);
    }

    @AuditarEliminacion(entidad = "CLIENTE", tipo = Cliente.class)
    public void eliminar(Long id) {
        clienteRepository.deleteById(id);
    }

}
