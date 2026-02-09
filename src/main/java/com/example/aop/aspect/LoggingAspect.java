package com.example.aop.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * AOP의 각 속성별 기능을 테스트하기 위한 Aspect 클래스
 */
@Aspect
@Component
public class LoggingAspect {

    /**
     * Pointcut 정의: com.example.aop.service 패키지의 모든 메서드
     */
    @Pointcut("execution(* com.example.aop.service.*.*(..))")
    public void serviceMethods() {
    }

    /**
     * @Before: 메서드 실행 전에 실행되는 Advice
     * JoinPoint를 통해 메서드 정보에 접근 가능
     */
    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        System.out.println("========================================");
        System.out.println("[@Before] 메서드 실행 전");
        System.out.println("메서드: " + joinPoint.getSignature().getName());
        System.out.println("클래스: " + joinPoint.getTarget().getClass().getSimpleName());
        System.out.println("파라미터: " + Arrays.toString(joinPoint.getArgs()));
        System.out.println("========================================");
    }

    /**
     * @After: 메서드 실행 후 (정상 종료 또는 예외 발생 모두) 실행되는 Advice
     * finally 블록과 유사한 동작
     */
    @After("serviceMethods()")
    public void logAfter(JoinPoint joinPoint) {
        System.out.println("========================================");
        System.out.println("[@After] 메서드 실행 후 (항상 실행)");
        System.out.println("메서드: " + joinPoint.getSignature().getName());
        System.out.println("========================================");
    }

    /**
     * @AfterReturning: 메서드가 정상적으로 반환된 후 실행되는 Advice
     * 반환값에 접근 가능
     */
    @AfterReturning(pointcut = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        System.out.println("========================================");
        System.out.println("[@AfterReturning] 메서드 정상 반환 후");
        System.out.println("메서드: " + joinPoint.getSignature().getName());
        System.out.println("반환값: " + result);
        System.out.println("========================================");
    }

    /**
     * @AfterThrowing: 메서드에서 예외가 발생한 후 실행되는 Advice
     * 발생한 예외에 접근 가능
     */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
    public void logAfterThrowing(JoinPoint joinPoint, Exception exception) {
        System.out.println("========================================");
        System.out.println("[@AfterThrowing] 예외 발생 후");
        System.out.println("메서드: " + joinPoint.getSignature().getName());
        System.out.println("예외 타입: " + exception.getClass().getSimpleName());
        System.out.println("예외 메시지: " + exception.getMessage());
        System.out.println("========================================");
    }

    /**
     * @Around: 메서드 실행 전후 모두 제어 가능한 Advice
     * ProceedingJoinPoint를 통해 메서드 실행을 제어할 수 있음
     * 가장 강력하지만 주의해서 사용해야 함
     */
    @Around("execution(* com.example.aop.service.UserService.processData(..))")
    public Object logAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("========================================");
        System.out.println("[@Around] 메서드 실행 전");
        System.out.println("메서드: " + proceedingJoinPoint.getSignature().getName());
        System.out.println("파라미터: " + Arrays.toString(proceedingJoinPoint.getArgs()));

        long startTime = System.currentTimeMillis();

        try {
            // 실제 메서드 실행
            Object result = proceedingJoinPoint.proceed();

            long endTime = System.currentTimeMillis();
            System.out.println("[@Around] 메서드 실행 후");
            System.out.println("실행 시간: " + (endTime - startTime) + "ms");
            System.out.println("반환값: " + result);
            System.out.println("========================================");

            return result;
        } catch (Exception e) {
            System.out.println("[@Around] 예외 발생: " + e.getMessage());
            System.out.println("========================================");
            throw e;
        }
    }
}
