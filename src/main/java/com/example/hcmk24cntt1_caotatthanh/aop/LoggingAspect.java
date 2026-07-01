package com.example.hcmk24cntt1_caotatthanh.aop;

import com.example.hcmk24cntt1_caotatthanh.dto.ApplicationDtos.ApplicationResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.example.hcmk24cntt1_caotatthanh.service..*(..))")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        try {
            return joinPoint.proceed();
        } finally {
            long elapsed = System.currentTimeMillis() - start;
            log.info("{} executed in {} ms", joinPoint.getSignature().toShortString(), elapsed);
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.example.hcmk24cntt1_caotatthanh.service.ApplicationService.apply(..))",
            returning = "result")
    public void logApplyJob(Object result) {
        if (result instanceof ApplicationResponse response) {
            log.info("Candidate ID: {} applied for Job ID: {}", response.candidateId(), response.jobId());
        }
    }
}
