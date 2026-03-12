package com.roque.ventas.aop;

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

import com.roque.ventas.annotation.AuditarEliminacion;
import com.roque.ventas.service.AuditoriaCambioService;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditoriaEliminacionAspect {

    private final AuditoriaCambioService auditoriaCambioService;
    private final EntityManager entityManager;

    @Around("@annotation(auditarEliminacion)")
    public Object auditarEliminacion(ProceedingJoinPoint joinPoint, AuditarEliminacion auditarEliminacion) throws Throwable {

        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        String username = Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getName)
                .orElse("ANONIMO");

        String entidad = auditarEliminacion.entidad();
        String metodoHttp = request.getMethod();
        String endpoint = request.getRequestURI();

        Object id = extraerId(joinPoint.getArgs());

        Class<?> entityClass = auditarEliminacion.tipo();

        Object antes = (id != null && entityClass != null)
                ? entityManager.find(entityClass, id)
                : null;

        Object antesClonado = auditoriaCambioService.deepCopy(antes);

        Object resultado = joinPoint.proceed();

        Object despuesClonado = null;

        auditoriaCambioService.registrar(
                entidad,
                username,
                metodoHttp,
                endpoint,
                antesClonado,
                despuesClonado,
                "Eliminación de entidad " + entidad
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

