package com.roque.ventas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.roque.ventas.entity.Venta;

@Repository
public interface VentaRepository extends JpaRepository<Venta, Long> {

}
