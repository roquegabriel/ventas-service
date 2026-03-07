package com.roque.ventas.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import com.roque.ventas.entity.Cliente;

@Service
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

}
