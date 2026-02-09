package com.example.aop.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 성능 모니터링을 위한 커스텀 어노테이션
 * 이 어노테이션이 붙은 메서드는 실행 시간이 측정됩니다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PerformanceMonitor {
    /**
     * 경고 임계값 (밀리초). 이 시간을 초과하면 경고 로그가 출력됩니다.
     */
    long threshold() default 1000;
    
    /**
     * 성능 측정 단위
     */
    String unit() default "ms";
}
