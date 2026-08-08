package com.roque.ventas.infrastructure.aop;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.roque.ventas.annotation.AuditarConsulta;
import com.roque.ventas.infrastructure.audit.AuditoriaConsultaService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditoriaConsultaAspect {

    private final AuditoriaConsultaService auditoriaConsultaService;

    @Before("@annotation(auditarConsulta)")
    public void auditar(JoinPoint joinPoint, AuditarConsulta auditarConsulta) {

        HttpServletRequest request =
                ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        auditoriaConsultaService.registrar(
                request,
                auditarConsulta.entidad(),
                auditarConsulta.descripcion(),
                joinPoint.getArgs()
        );
    }
}

