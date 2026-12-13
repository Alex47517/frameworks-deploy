package edu.sumdu.web;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.slf4j.*;

@Aspect
@Component
public class CommentServiceLoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(CommentServiceLoggingAspect.class);

    @Around("execution(* sumdu.edu.ua.core.service.CommentService.delete(..))")
    public Object logDeleteCall(ProceedingJoinPoint point) throws Throwable {
        long start = System.nanoTime();
        Object[] args = point.getArgs();
        log.info("delete bookId={} commentId={} createdAt={}", args[0], args[1], args[2]);
        try {
            Object result = point.proceed();
            log.info("delete OK in {} ms", (System.nanoTime() - start) / 1_000_000);
            return result;
        } catch (Throwable ex) {
            log.warn("delete failed in {} ms: {}", (System.nanoTime() - start) / 1_000_000,
                    ex.getClass().getSimpleName());
            throw ex;
        }
    }
}
