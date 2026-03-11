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
@Table(name = "auditoria_cambios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditoriaCambio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String entidad;

    private String username;

    private String metodoHttp;

    private String endpoint;

    private LocalDateTime fecha;

    @Column(columnDefinition = "TEXT")
    private String antes;

    @Column(columnDefinition = "TEXT")
    private String despues;

    @Column(columnDefinition = "TEXT")
    private String detalle;
}

