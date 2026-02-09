package com.example.aop.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * AOP 실행 순서를 명시적으로 제어하는 예제
 * @Order 어노테이션을 사용하여 실행 순서를 지정합니다.
 * 
 * 실행 순서 규칙:
 * 1. @Order 값이 작을수록 먼저 실행 (낮은 숫자 = 높은 우선순위)
 * 2. @Order가 없으면 비결정적 (클래스 이름, 빈 생성 순서 등에 따라 달라질 수 있음)
 * 3. 같은 @Order 값을 가진 경우 비결정적
 */
@Aspect
@Component
public class OrderExampleAspect {

    /**
     * @Order(1): 가장 먼저 실행되는 Advice
     * 외부에서 내부로 실행: Order 1 -> Order 2 -> 실제 메서드 -> Order 2 (후처리) -> Order 1 (후처리)
     */
    @Order(1)
    @Around("execution(* com.example.aop.service.UserService.createUser(..))")
    public Object firstAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓");
        System.out.println("┃ [Order 1] 가장 먼저 실행 (외부 래퍼)    ┃");
        System.out.println("┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛");
        
        try {
            Object result = proceedingJoinPoint.proceed();
            
            System.out.println("┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓");
            System.out.println("┃ [Order 1] 가장 나중에 후처리 (외부 래퍼) ┃");
            System.out.println("┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛");
            
            return result;
        } catch (Exception e) {
            System.out.println("┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓");
            System.out.println("┃ [Order 1] 예외 처리 (외부 래퍼)         ┃");
            System.out.println("┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛");
            throw e;
        }
    }

    /**
     * @Order(2): 두 번째로 실행되는 Advice
     * Order 1 다음에 실행됩니다.
     */
    @Order(2)
    @Around("execution(* com.example.aop.service.UserService.createUser(..))")
    public Object secondAdvice(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        System.out.println("┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓");
        System.out.println("┃ [Order 2] 두 번째로 실행 (내부 래퍼)     ┃");
        System.out.println("┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛");
        
        try {
            Object result = proceedingJoinPoint.proceed();
            
            System.out.println("┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓");
            System.out.println("┃ [Order 2] 두 번째로 후처리 (내부 래퍼)  ┃");
            System.out.println("┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛");
            
            return result;
        } catch (Exception e) {
            System.out.println("┏━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┓");
            System.out.println("┃ [Order 2] 예외 처리 (내부 래퍼)         ┃");
            System.out.println("┗━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━┛");
            throw e;
        }
    }
}
