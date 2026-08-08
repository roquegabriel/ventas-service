package com.roque.ventas.infrastructure.audit;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.roque.ventas.entity.AuditoriaConsulta;
import com.roque.ventas.repository.AuditoriaConsultaRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditoriaConsultaService {

    private final AuditoriaConsultaRepository repo;

    public void registrar(HttpServletRequest request, String entidad, String descripcion, Object[] args) {

        String username = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getName)
                .orElse("ANONIMO");

        AuditoriaConsulta audit = AuditoriaConsulta.builder()
                .username(username)
                .entidad(entidad)
                .metodoHttp(request.getMethod())
                .endpoint(request.getRequestURI())
                .ip(request.getRemoteAddr())
                .userAgent(request.getHeader("User-Agent"))
                .fecha(LocalDateTime.now())
                .descripcion(descripcion)
                .parametros(serializar(args))
                .build();

        repo.save(audit);
    }

    private String serializar(Object[] args) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
            return mapper.writeValueAsString(args);
        } catch (Exception e) {
            return "Error serializando parámetros";
        }
    }
}

