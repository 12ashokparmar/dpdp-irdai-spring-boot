package com.compliance.dpdpirdai.consent;

import com.compliance.dpdpirdai.annotation.RequiresConsent;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.core.ParameterNameDiscoverer;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;

import java.lang.reflect.Method;

@Aspect
public class ConsentAspect {

    private final ConsentService consentService;
    private final ExpressionParser expressionParser = new SpelExpressionParser();
    private final ParameterNameDiscoverer parameterNameDiscoverer = new DefaultParameterNameDiscoverer();

    public ConsentAspect(ConsentService consentService) {
        this.consentService = consentService;
    }

    @Around("@annotation(requiresConsent)")
    public Object enforceConsent(ProceedingJoinPoint joinPoint, RequiresConsent requiresConsent) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        Object[] args = joinPoint.getArgs();

        String dataPrincipalId = resolveDataPrincipalId(method, args, requiresConsent.principalIdExpression());
        consentService.requireConsent(dataPrincipalId, requiresConsent.purpose());
        return joinPoint.proceed();
    }

    private String resolveDataPrincipalId(Method method, Object[] args, String expression) {
        StandardEvaluationContext context = new StandardEvaluationContext();

        String[] paramNames = parameterNameDiscoverer.getParameterNames(method);
        if (paramNames != null) {
            for (int i = 0; i < paramNames.length && i < args.length; i++) {
                context.setVariable(paramNames[i], args[i]);
            }
        }
        for (int i = 0; i < args.length; i++) {
            context.setVariable("p" + i, args[i]);
        }

        Object result = expressionParser.parseExpression(expression).getValue(context);
        if (result == null) {
            throw new IllegalStateException(
                    "Could not resolve a data principal id from expression '" + expression
                            + "' on method " + method.getName());
        }
        return result.toString();
    }
}
