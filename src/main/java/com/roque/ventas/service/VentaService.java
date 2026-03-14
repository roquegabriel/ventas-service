package com.roque.ventas.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.annotation.AuditarConsulta;
import com.roque.ventas.annotation.AuditarEliminacion;
import com.roque.ventas.dto.request.DetalleVentaRequestDTO;
import com.roque.ventas.dto.request.VentaRequestDTO;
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
    private final ProductoService productoService;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    

    @Transactional
    @AuditarCambio(entidad = "VENTA")
    public Venta registrarVenta(VentaRequestDTO dto) {

        Cliente cliente = clienteService.obtenerPorId(dto.getClienteId());
        Usuario usuario = usuarioService.obtenerPorId(dto.getUsuarioId());

        Venta venta = Venta.builder()
                .cliente(cliente)
                .usuario(usuario)
                .fecha(LocalDate.now())
                .detalles(new ArrayList<>())
                .build();

        BigDecimal total = BigDecimal.ZERO;

        for (DetalleVentaRequestDTO item : dto.getDetalles()) {

            Producto producto = productoService.obtenerPorId(item.getProductoId());

            productoService.descontarStock(producto.getId(), item.getCantidad());

            BigDecimal subtotal = producto.getPrecio()
                    .multiply(BigDecimal.valueOf(item.getCantidad()));

            DetalleVenta detalle = new DetalleVenta();

            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(subtotal);

            venta.agregarDetalle(detalle);

            total = total.add(subtotal);
        }

        venta.setTotal(total);

        return ventaRepository.save(venta);
    }

    public Venta obtenerPorId(Long id) {
        return ventaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Venta no encontrada"));
    }

    @AuditarConsulta(entidad = "VENTA", descripcion = "Listado de ventas")
    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    
    @AuditarEliminacion(entidad = "VENTA", tipo = Venta.class)
    public void eliminarVenta(Venta venta) {
        ventaRepository.delete(venta);
    }

}
