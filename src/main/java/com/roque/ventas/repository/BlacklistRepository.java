package com.roque.ventas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roque.ventas.entity.BlacklistedToken;

public interface BlacklistRepository extends JpaRepository<BlacklistedToken, String> {

}
