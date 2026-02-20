package com.eactive.eai.custom.lms.support;

import com.eactive.eai.custom.lms.support.CustomCircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;

@Aspect
@Component
@Profile("lms")
public class CustomCircuitBreakerAspect {

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @Around("@annotation(customCircuitBreaker)")
    public Object circuitBreakerAround(ProceedingJoinPoint pjp, CustomCircuitBreaker customCircuitBreaker) throws Throwable {
        String backend = customCircuitBreaker.name();
        CircuitBreaker circuitBreaker = circuitBreakerRegistry.circuitBreaker(backend);
        String fallbackMethodName = customCircuitBreaker.fallbackMethod();

        try {
            return circuitBreaker.executeSupplier(() -> {
                try{
                    return pjp.proceed();
                }catch(Throwable throwable){
                    throw new RuntimeException(throwable);
                }
            });
        } catch (Exception e) {
            if (!fallbackMethodName.isEmpty()) {
                MethodSignature signature = (MethodSignature) pjp.getSignature();
                Class<?>[] fallbackParams = Arrays.copyOf(signature.getParameterTypes(), signature.getParameterTypes().length + 1);
                fallbackParams[fallbackParams.length-1] = Throwable.class;
                Method fallbackMethod = pjp.getTarget().getClass().getMethod(fallbackMethodName,fallbackParams);
                if (fallbackMethod != null) {
                    Object[] fallbackArgs = Arrays.copyOf(pjp.getArgs(), pjp.getArgs().length + 1);
                    fallbackArgs[fallbackArgs.length - 1] = e.getCause();
                    return fallbackMethod.invoke(pjp.getTarget(), fallbackArgs);
                }
            }

            throw e;

        }
    }
}
