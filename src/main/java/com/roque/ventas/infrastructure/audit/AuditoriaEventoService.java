package com.roque.ventas.infrastructure.audit;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.roque.ventas.entity.AuditoriaEvento;
import com.roque.ventas.repository.AuditoriaEventoRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuditoriaEventoService {

	private final AuditoriaEventoRepository auditoriaEventoRepository;

	public void registrarEvento(String username, String accion, HttpServletRequest request, String detalle) {

		AuditoriaEvento evento = AuditoriaEvento.builder().username(username).accion(accion)
				.metodoHttp(request.getMethod()).endpoint(request.getRequestURI()).ip(request.getRemoteAddr())
				.userAgent(request.getHeader("User-Agent")).fecha(LocalDateTime.now()).detalle(detalle).build();

		auditoriaEventoRepository.save(evento);
	}
}
