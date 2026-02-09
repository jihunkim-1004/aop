package com.example.aop.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 메서드 실행 로깅을 위한 커스텀 어노테이션
 * 이 어노테이션이 붙은 메서드는 자동으로 실행 로그가 기록됩니다.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface LogExecution {
    /**
     * 로그 레벨 (기본값: INFO)
     */
    String level() default "INFO";
    
    /**
     * 로그에 포함할 추가 정보
     */
    String description() default "";
}
