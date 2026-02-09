package com.example.aop.service;

import com.example.aop.annotation.LogExecution;
import com.example.aop.annotation.PerformanceMonitor;
import com.example.aop.model.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    /**
     * @LogExecution 어노테이션 예제
     * 이 메서드는 어노테이션 기반 AOP가 적용됩니다.
     */
    @LogExecution(level = "INFO", description = "사용자 ID로 사용자 정보 조회")
    public User getUserById(Long id) {
        System.out.println("UserService.getUserById 실행: " + id);
        return new User(id, "홍길동", "hong@example.com");
    }

    /**
     * @LogExecution과 @PerformanceMonitor 어노테이션을 함께 사용하는 예제
     * 두 개의 어노테이션이 모두 적용되어 각각의 Advice가 실행됩니다.
     */
    @LogExecution(level = "INFO", description = "새로운 사용자 생성")
    @PerformanceMonitor(threshold = 500, unit = "ms")
    public User createUser(String name, String email) {
        System.out.println("UserService.createUser 실행: " + name + ", " + email);
        // 성능 테스트를 위한 지연
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return new User(1L, name, email);
    }

    /**
     * @PerformanceMonitor 어노테이션 예제
     * 실행 시간이 임계값(1000ms)을 초과하면 경고가 출력됩니다.
     */
    @PerformanceMonitor(threshold = 1000, unit = "ms")
    public void updateUser(Long id, String name) {
        System.out.println("UserService.updateUser 실행: " + id + ", " + name);
    }

    /**
     * @LogExecution 어노테이션 예제 (예외 발생 케이스)
     * 예외가 발생해도 로깅이 정상적으로 동작합니다.
     */
    @LogExecution(level = "WARN", description = "사용자 삭제 (예외 발생 가능)")
    public void deleteUser(Long id) throws Exception {
        System.out.println("UserService.deleteUser 실행: " + id);
        if (id < 0) {
            throw new IllegalArgumentException("유효하지 않은 ID입니다: " + id);
        }
    }

    public String processData(String data) {
        System.out.println("UserService.processData 실행: " + data);
        return "처리된 데이터: " + data;
    }
    
    /**
     * 어노테이션이 없는 메서드 예제
     * 이 메서드는 어노테이션 기반 AOP가 적용되지 않습니다.
     * (기존 LoggingAspect의 Pointcut에는 여전히 적용됩니다)
     */
    @PerformanceMonitor(threshold = 2000, unit = "ms")
    public String slowOperation(String input) {
        System.out.println("UserService.slowOperation 실행: " + input);
        // 성능 테스트를 위한 긴 지연
        try {
            Thread.sleep(1500); // 1.5초 지연 (임계값 2000ms 초과하지 않음)
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "느린 작업 완료: " + input;
    }
}
