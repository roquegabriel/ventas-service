package com.roque.ventas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.annotation.AuditarEliminacion;
import com.roque.ventas.entity.Cliente;
import com.roque.ventas.entity.DetalleVenta;
import com.roque.ventas.entity.Producto;
import com.roque.ventas.entity.Usuario;
import com.roque.ventas.entity.Venta;
import com.roque.ventas.repository.VentaRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final ProductoService productoService;

    @Transactional
    @AuditarCambio(entidad = "VENTA")
    public Venta registrarVenta(Long clienteId, Long usuarioId, List<DetalleVenta> detalles) {

        Cliente cliente = clienteService.obtenerPorId(clienteId);
        Usuario usuario = usuarioService.obtenerPorId(usuarioId);

        Venta venta = Venta.builder()
                .cliente(cliente)
                .usuario(usuario)
                .fecha(LocalDate.now())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVenta d : detalles) {

            Producto producto = productoService.obtenerPorId(d.getProducto().getId());

            // Validar stock
            productoService.descontarStock(producto.getId(), d.getCantidad());

            // Calcular subtotal
            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(d.getCantidad()));

            d.setVenta(venta);
            d.setPrecioUnitario(producto.getPrecio());
            d.setSubtotal(subtotal);

            total = total.add(subtotal);
        }

        venta.setDetalles(detalles);
        venta.setTotal(total);

        return ventaRepository.save(venta);
    }

    public Venta obtenerPorId(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }

    public List<Venta> listar() {
        return ventaRepository.findAll();
    }
    
    @AuditarEliminacion(entidad = "VENTA", tipo = Venta.class)
    public void eliminarVenta(Venta venta) {
        ventaRepository.delete(venta);
    }

}
