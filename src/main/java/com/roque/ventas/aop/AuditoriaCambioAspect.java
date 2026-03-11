package com.roque.ventas.aop;

import java.util.Map;
import java.util.Optional;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.repository.ClienteRepository;
import com.roque.ventas.service.AuditoriaCambioService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditoriaCambioAspect {

    private final AuditoriaCambioService auditoriaCambioService;
    private final ClienteRepository clienteRepository; 

    @Around("@annotation(auditarCambio)")
    public Object auditar(ProceedingJoinPoint joinPoint, AuditarCambio auditarCambio) throws Throwable {

        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        String username = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getName)
                .orElse("ANONIMO");

        String entidad = auditarCambio.entidad();
        String metodoHttp = request.getMethod();
        String endpoint = request.getRequestURI();

        Long id = (Long) joinPoint.getArgs()[0];

        Object antes = clienteRepository.findById(id).orElse(null);
        Object antesClonado = deepCopy(antes);

        Object resultado = joinPoint.proceed();
        Object despuesClonado = deepCopy(resultado);

        auditoriaCambioService.registrar(
                entidad,
                username,
                metodoHttp,
                endpoint,
                antesClonado,
                despuesClonado,
                "Cambio en entidad " + entidad
        );

        return resultado;
    }
    
	private Object deepCopy(Object obj) {
	    try {
	        ObjectMapper mapper = new ObjectMapper();
	        mapper.registerModule(new JavaTimeModule());
	        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

	        String json = mapper.writeValueAsString(obj);
	        return mapper.readValue(json, Map.class); 
	    } catch (Exception e) {
	        return "Error serializando objeto";
	    }
	}
}
