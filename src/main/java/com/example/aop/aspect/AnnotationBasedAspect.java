package com.example.aop.aspect;

import com.example.aop.annotation.LogExecution;
import com.example.aop.annotation.PerformanceMonitor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;

import org.springframework.core.annotation.Order;

/**
 * 어노테이션 기반 AOP 예제
 * 커스텀 어노테이션을 사용하여 특정 메서드에만 AOP를 적용합니다.
 * 
 * 실행 순서:
 * - @Order 어노테이션으로 명시적으로 순서 지정 가능
 * - @Order가 없으면 비결정적 (클래스 이름 알파벳 순서 등)
 */
@Aspect
@Component
public class AnnotationBasedAspect {

    /**
     * @LogExecution 어노테이션이 붙은 메서드에 적용되는 Advice
     * @annotation을 사용하여 어노테이션 기반 Pointcut을 정의합니다.
     * 
     * @Order(2): PerformanceMonitor보다 나중에 실행
     * (낮은 숫자 = 높은 우선순위, 먼저 실행)
     */
    @Order(2)
    @Around("@annotation(com.example.aop.annotation.LogExecution)")
    public Object logExecution(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) proceedingJoinPoint.getSignature();
        Method method = signature.getMethod();
        LogExecution logExecution = method.getAnnotation(LogExecution.class);
        
        String level = logExecution.level();
        String description = logExecution.description();
        String methodName = method.getName();
        
        System.out.println("╔════════════════════════════════════════╗");
        System.out.println("║ [@LogExecution] 어노테이션 기반 로깅  ║");
        System.out.println("╠════════════════════════════════════════╣");
        System.out.println("║ 메서드: " + String.format("%-28s", methodName) + "║");
        System.out.println("║ 레벨: " + String.format("%-30s", level) + "║");
        if (!description.isEmpty()) {
            System.out.println("║ 설명: " + String.format("%-30s", description) + "║");
        }
        System.out.println("║ 실행 전                            ║");
        System.out.println("╚════════════════════════════════════════╝");
        
        try {
            Object result = proceedingJoinPoint.proceed();
            
            System.out.println("╔════════════════════════════════════════╗");
            System.out.println("║ [@LogExecution] 실행 완료              ║");
            System.out.println("║ 메서드: " + String.format("%-28s", methodName) + "║");
            System.out.println("║ 반환값: " + String.format("%-28s", result != null ? result.toString() : "null") + "║");
            System.out.println("╚════════════════════════════════════════╝");
            
            return result;
        } catch (Exception e) {
            System.out.println("╔════════════════════════════════════════╗");
            System.out.println("║ [@LogExecution] 예외 발생             ║");
            System.out.println("║ 메서드: " + String.format("%-28s", methodName) + "║");
            System.out.println("║ 예외: " + String.format("%-30s", e.getClass().getSimpleName()) + "║");
            System.out.println("║ 메시지: " + String.format("%-28s", e.getMessage()) + "║");
            System.out.println("╚════════════════════════════════════════╝");
            throw e;
        }
    }

    /**
     * @PerformanceMonitor 어노테이션이 붙은 메서드에 적용되는 Advice
     * 실행 시간을 측정하고 임계값을 초과하면 경고를 출력합니다.
     * 
     * @Order(1): LogExecution보다 먼저 실행
     * (낮은 숫자 = 높은 우선순위, 먼저 실행)
     * 
     * 실행 순서:
     * 1. PerformanceMonitor (Order 1) - 시작
     * 2. LogExecution (Order 2) - 시작
     * 3. 실제 메서드 실행
     * 4. LogExecution (Order 2) - 종료
     * 5. PerformanceMonitor (Order 1) - 종료
     */
    @Order(1)
    @Around("@annotation(com.example.aop.annotation.PerformanceMonitor)")
    public Object monitorPerformance(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) proceedingJoinPoint.getSignature();
        Method method = signature.getMethod();
        PerformanceMonitor performanceMonitor = method.getAnnotation(PerformanceMonitor.class);
        
        long threshold = performanceMonitor.threshold();
        String methodName = method.getName();
        
        System.out.println("┌────────────────────────────────────────┐");
        System.out.println("│ [@PerformanceMonitor] 성능 측정 시작  │");
        System.out.println("│ 메서드: " + String.format("%-28s", methodName) + "│");
        System.out.println("│ 임계값: " + String.format("%-28s", threshold + "ms") + "│");
        System.out.println("└────────────────────────────────────────┘");
        
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = proceedingJoinPoint.proceed();
            
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            System.out.println("┌────────────────────────────────────────┐");
            System.out.println("│ [@PerformanceMonitor] 성능 측정 완료 │");
            System.out.println("│ 메서드: " + String.format("%-28s", methodName) + "│");
            System.out.println("│ 실행 시간: " + String.format("%-24s", executionTime + "ms") + "│");
            
            if (executionTime > threshold) {
                System.out.println("│ ⚠️  경고: 임계값(" + threshold + "ms) 초과!     │");
            } else {
                System.out.println("│ ✓ 정상: 임계값 이내 실행              │");
            }
            System.out.println("└────────────────────────────────────────┘");
            
            return result;
        } catch (Exception e) {
            long endTime = System.currentTimeMillis();
            long executionTime = endTime - startTime;
            
            System.out.println("┌────────────────────────────────────────┐");
            System.out.println("│ [@PerformanceMonitor] 예외 발생        │");
            System.out.println("│ 메서드: " + String.format("%-28s", methodName) + "│");
            System.out.println("│ 실행 시간: " + String.format("%-24s", executionTime + "ms (예외 발생)") + "│");
            System.out.println("│ 예외: " + String.format("%-30s", e.getClass().getSimpleName()) + "│");
            System.out.println("└────────────────────────────────────────┘");
            throw e;
        }
    }
}
