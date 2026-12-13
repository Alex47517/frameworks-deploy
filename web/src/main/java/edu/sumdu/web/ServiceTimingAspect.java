package edu.sumdu.web;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.slf4j.*;

@Aspect
@Component
public class ServiceTimingAspect {
    private static final Logger log = LoggerFactory.getLogger(ServiceTimingAspect.class);

    @Around("execution(* sumdu.edu.ua.core.service..*(..)) || execution(* edu.sumdu.core.*Service.*(..))")
    public Object time(ProceedingJoinPoint point) throws Throwable {
        long start = System.nanoTime();
        try {
            return point.proceed();
        } finally {
            log.info("{} {} us", point.getSignature().toShortString(), (System.nanoTime() - start) / 1000);
        }
    }
}
