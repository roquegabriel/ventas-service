package com.roque.ventas.infrastructure.adapter.out.jpa;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.roque.ventas.application.port.out.VentaRepositoryPort;
import com.roque.ventas.entity.Venta;
import com.roque.ventas.repository.VentaRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class VentaJpaAdapter implements VentaRepositoryPort{
	
	private final VentaRepository ventaRepository;

	@Override
	public Venta save(Venta venta) {
		return ventaRepository.save(venta);
	}

	@Override
	public Optional<Venta> findById(Long id) {
		return ventaRepository.findById(id);
	}

	@Override
	public List<Venta> findAll() {
		return ventaRepository.findAll();
	}

}
