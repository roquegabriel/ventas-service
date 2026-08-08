package com.roque.ventas.infrastructure.aop;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.infrastructure.audit.AuditoriaCambioService;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditoriaCambioAspect {

    private final AuditoriaCambioService auditoriaCambioService;
    private final EntityManager entityManager;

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

        Object id = extraerId(joinPoint.getArgs());

        Class<?> entityClass = obtenerClaseEntidad(joinPoint);

        Object antes = (id != null && entityClass != null)
                ? entityManager.find(entityClass, id)
                : null;

        Object antesClonado = auditoriaCambioService.deepCopy(antes);

        Object resultado = joinPoint.proceed();

        Object despuesClonado = auditoriaCambioService.deepCopy(resultado);
        
        String detalle;
        if (antes == null && despuesClonado != null) {
            detalle = "Creación de entidad " + entidad;
        } else if (antes != null && despuesClonado != null) {
            detalle = "Modificación de entidad " + entidad;
        } else {
            detalle = "Cambio en entidad " + entidad;
        }

        auditoriaCambioService.registrar(
                entidad,
                username,
                metodoHttp,
                endpoint,
                antesClonado,
                despuesClonado,
                detalle
        );

        return resultado;
    }

    private Object extraerId(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof Long) {
                return arg;
            }
            try {
                Field idField = arg.getClass().getDeclaredField("id");
                idField.setAccessible(true);
                return idField.get(arg);
            } catch (Exception ignored) {}
        }
        return null;
    }

    private Class<?> obtenerClaseEntidad(ProceedingJoinPoint joinPoint) {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        return method.getReturnType();
    }

}


