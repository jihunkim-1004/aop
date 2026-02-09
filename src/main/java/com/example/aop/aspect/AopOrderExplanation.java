package com.example.aop.aspect;

/**
 * AOP 실행 순서 결정 메커니즘 설명
 * 
 * ============================================
 * Spring AOP 실행 순서 결정 규칙
 * ============================================
 * 
 * 1. @Order 어노테이션 사용 (명시적 순서 지정)
 *    - @Order(1) < @Order(2) < @Order(3) ...
 *    - 낮은 숫자 = 높은 우선순위 = 먼저 실행
 *    - @Order가 없으면 Integer.MAX_VALUE로 간주
 * 
 * 2. @Order가 없는 경우 (비결정적)
 *    - 클래스 이름 알파벳 순서
 *    - 빈 생성 순서
 *    - 컴파일 순서 등
 *    - 따라서 @Order를 명시하는 것이 권장됨
 * 
 * 3. Advice 타입별 실행 순서
 *    - @Around는 다른 Advice 타입과 함께 사용될 때 특별한 동작
 *    - @Before는 @Around 내부의 proceed() 전에 실행
 *    - @After, @AfterReturning, @AfterThrowing은 @Around 내부의 proceed() 후에 실행
 * 
 * 4. 여러 @Around Advice가 적용된 경우
 *    - 외부에서 내부로 실행 (스택 구조)
 *    - Order 1 (시작) -> Order 2 (시작) -> 실제 메서드 -> Order 2 (종료) -> Order 1 (종료)
 * 
 * ============================================
 * 예제: createUser() 메서드 실행 순서
 * ============================================
 * 
 * createUser()에 @LogExecution과 @PerformanceMonitor가 모두 적용된 경우:
 * 
 * 1. LoggingAspect.logBefore() [@Before]
 * 2. AnnotationBasedAspect.monitorPerformance() [@Around, Order 1] - 시작
 * 3. AnnotationBasedAspect.logExecution() [@Around, Order 2] - 시작
 * 4. UserService.createUser() [실제 메서드]
 * 5. AnnotationBasedAspect.logExecution() [@Around, Order 2] - 종료
 * 6. AnnotationBasedAspect.monitorPerformance() [@Around, Order 1] - 종료
 * 7. LoggingAspect.logAfter() [@After]
 * 8. LoggingAspect.logAfterReturning() [@AfterReturning]
 * 
 * ============================================
 * 왜 PerformanceMonitor가 먼저 실행되는가?
 * ============================================
 * 
 * 현재 코드에서는 @Order(1)로 설정되어 있기 때문입니다.
 * 
 * 만약 @Order를 제거하면:
 * - 클래스 이름 알파벳 순서: "AnnotationBasedAspect" < "LoggingAspect"
 * - 메서드 이름 알파벳 순서: "logExecution" < "monitorPerformance"
 * - 하지만 이것은 보장되지 않으므로 @Order 사용을 권장합니다.
 * 
 * ============================================
 * 권장 사항
 * ============================================
 * 
 * 1. 항상 @Order를 명시적으로 사용
 * 2. 의미 있는 순서 값 사용 (10, 20, 30 등 간격을 두어 중간에 추가 가능)
 * 3. 문서화: 실행 순서가 중요한 경우 주석으로 명시
 */
public class AopOrderExplanation {
    // 이 클래스는 설명용입니다.
}
