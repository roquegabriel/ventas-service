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

import com.roque.ventas.annotation.AuditarCambio;
import com.roque.ventas.service.AuditoriaCambioService;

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

        // 1. Obtener ID del primer argumento (genérico)
        Object id = extraerId(joinPoint.getArgs());

        // 2. Obtener clase de la entidad desde el método
        Class<?> entityClass = obtenerClaseEntidad(joinPoint);

        // 3. Obtener estado ANTES desde la base
        Object antes = (id != null && entityClass != null)
                ? entityManager.find(entityClass, id)
                : null;

        Object antesClonado = auditoriaCambioService.deepCopy(antes);

        // 4. Ejecutar el método real
        Object resultado = joinPoint.proceed();

        // 5. Estado DESPUÉS
        Object despuesClonado = auditoriaCambioService.deepCopy(resultado);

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

    // ---------------------------
    // Métodos auxiliares genéricos
    // ---------------------------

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

