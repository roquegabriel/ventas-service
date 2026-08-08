package com.roque.ventas.application.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;

import org.springframework.stereotype.Service;

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.application.port.in.CrearVentaUseCase;
import com.roque.ventas.application.port.in.ObtenerVentaUseCase;
import com.roque.ventas.application.port.out.VentaRepositoryPort;
import com.roque.ventas.dto.request.DetalleVentaRequestDTO;
import com.roque.ventas.dto.request.VentaRequestDTO;
import com.roque.ventas.dto.response.VentaResponseDTO;
import com.roque.ventas.entity.Cliente;
import com.roque.ventas.entity.DetalleVenta;
import com.roque.ventas.entity.Producto;
import com.roque.ventas.entity.Usuario;
import com.roque.ventas.entity.Venta;
import com.roque.ventas.mapper.VentaMapper;
import com.roque.ventas.service.ClienteService;
import com.roque.ventas.service.ProductoService;
import com.roque.ventas.service.UsuarioService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VentaServiceImpl implements CrearVentaUseCase, ObtenerVentaUseCase {
	
	private final VentaRepositoryPort ventaRepositoryPort;
    private final ProductoService productoService;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final VentaMapper ventaMapper;

    @Override
    @Transactional
    @AuditarCambio(entidad = "VENTA")
    public VentaResponseDTO registrarVenta(VentaRequestDTO dto) {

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

        Venta guardada = ventaRepositoryPort.save(venta);

        return ventaMapper.toResponse(guardada);
    }
	
	@Override
	public VentaResponseDTO obtenerPorId(Long id) {
		return null;
	}

}
