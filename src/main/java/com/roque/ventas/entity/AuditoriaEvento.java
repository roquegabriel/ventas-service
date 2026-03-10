package com.roque.ventas.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "auditoria_eventos")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaEvento {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String username;

	private String accion; // LOGIN, LOGOUT, REFRESH, ACCESO_DENEGADO, etc.

	private String metodoHttp;

	private String endpoint;

	private String ip;

	private String userAgent;

	private LocalDateTime fecha;

	@Column(columnDefinition = "TEXT")
	private String detalle; // info adicional
}
