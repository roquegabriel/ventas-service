package com.roque.ventas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.annotation.AuditarEliminacion;
import com.roque.ventas.entity.Producto;
import com.roque.ventas.repository.ProductoRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    public Producto crearProducto(Producto producto) {
        return productoRepository.save(producto);
    }

    public Producto obtenerPorId(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
    }

    public List<Producto> listar() {
        return productoRepository.findAll();
    }

    @AuditarCambio(entidad = "PRODUCTO")
    public Producto actualizar(Long id, Producto datos) {
        Producto producto = obtenerPorId(id);
        producto.setNombre(datos.getNombre());
        producto.setDescripcion(datos.getDescripcion());
        producto.setPrecio(datos.getPrecio());
        producto.setStock(datos.getStock());
        return productoRepository.save(producto);
    }

    @Transactional
    public void descontarStock(Long productoId, int cantidad) {
        Producto producto = obtenerPorId(productoId);

        if (producto.getStock() < cantidad) {
            throw new RuntimeException("Stock insuficiente para el producto: " + producto.getNombre());
        }

        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
    }
    
    @AuditarEliminacion(entidad = "PRODUCTO", tipo = Producto.class)
    public void eliminarProducto(Long id) {
        productoRepository.deleteById(id);
    }

}
