package com.compliance.dpdpirdai.audit;

import com.compliance.dpdpirdai.annotation.AuditAccess;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;

import java.lang.reflect.Method;

@Aspect
public class AuditAspect {

    private final AuditService auditService;
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    public AuditAspect(AuditService auditService) {
        this.auditService = auditService;
    }

    @Around("@annotation(auditAccess)")
    public Object audit(ProceedingJoinPoint joinPoint, AuditAccess auditAccess) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        String dataPrincipalId = resolveFirstStringArg(args);
        String argsSummary = auditAccess.logArguments() ? summarizeArgs(method, args) : null;

        try {
            Object result = joinPoint.proceed();
            auditService.log(auditAccess.action(), dataPrincipalId, null, argsSummary, true, null);
            return result;
        } catch (Throwable t) {
            auditService.log(auditAccess.action(), dataPrincipalId, null, argsSummary, false, t.getMessage());
            throw t;
        }
    }

    private String resolveFirstStringArg(Object[] args) {
        for (Object arg : args) {
            if (arg instanceof String s) {
                return s;
            }
        }
        return null;
    }

    private String summarizeArgs(Method method, Object[] args) {
        String[] names = parameterNameDiscoverer.getParameterNames(method);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            String name = (names != null && i < names.length) ? names[i] : ("arg" + i);
            sb.append(name).append('=').append(args[i]).append("; ");
        }
        return sb.toString();
    }
}
