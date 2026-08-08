package com.roque.ventas.application.port.out;

import java.util.List;
import java.util.Optional;

import com.roque.ventas.entity.Venta;

public interface VentaRepositoryPort {
	Venta save(Venta venta);
	Optional<Venta> findById(Long id);
	List<Venta>findAll();
}
