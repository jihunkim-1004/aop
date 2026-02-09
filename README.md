# Spring Boot AOP 테스트 프로젝트

이 프로젝트는 Spring Boot와 Gradle을 사용하여 AOP(Aspect-Oriented Programming)의 각 속성별 기능을 테스트하고 학습하기 위한 예제입니다.

## 프로젝트 구조

```
aop/
├── build.gradle
├── settings.gradle
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/aop/
    │   │   ├── AopApplication.java
    │   │   ├── annotation/
    │   │   │   ├── LogExecution.java       # 로깅 어노테이션
    │   │   │   └── PerformanceMonitor.java # 성능 모니터링 어노테이션
    │   │   ├── aspect/
    │   │   │   ├── LoggingAspect.java      # Pointcut 표현식 기반 AOP
    │   │   │   └── AnnotationBasedAspect.java # 어노테이션 기반 AOP
    │   │   ├── config/
    │   │   │   └── OpenApiConfig.java      # Swagger 설정
    │   │   ├── controller/
    │   │   │   └── UserController.java     # REST API 컨트롤러
    │   │   ├── model/
    │   │   │   └── User.java               # 도메인 모델
    │   │   └── service/
    │   │       └── UserService.java        # 비즈니스 로직 서비스
    │   └── resources/
    │       └── application.properties
    └── test/
        └── java/com/example/aop/
            └── AopTestApplicationTests.java # 테스트 코드
```

## AOP란?

AOP(Aspect-Oriented Programming)는 관점 지향 프로그래밍으로, 애플리케이션의 여러 부분에 걸쳐 공통적으로 사용되는 기능(로깅, 트랜잭션 관리, 보안 등)을 모듈화하여 관리하는 프로그래밍 패러다임입니다.

### AOP의 주요 개념

1. **Aspect**: 공통 관심사를 모듈화한 것 (예: 로깅, 트랜잭션)
2. **Join Point**: Advice가 적용될 수 있는 지점 (메서드 실행, 예외 발생 등)
3. **Pointcut**: Join Point를 선택하는 표현식
4. **Advice**: 특정 Join Point에서 실행되는 코드
5. **Target**: Advice가 적용되는 대상 객체

## AOP Advice 종류

Spring AOP는 5가지 유형의 Advice를 제공합니다:

### 1. @Before

**설명**: 메서드 실행 **전**에 실행되는 Advice입니다.

**특징**:
- JoinPoint를 통해 메서드 정보와 파라미터에 접근 가능
- 메서드 실행을 막을 수 없음 (읽기 전용)
- 예외를 던질 수 있지만, 이 경우 원본 메서드는 실행되지 않음

**사용 예시**:
```java
@Before("serviceMethods()")
public void logBefore(JoinPoint joinPoint) {
    System.out.println("메서드 실행 전: " + joinPoint.getSignature().getName());
}
```

**실행 순서**:
1. @Before Advice 실행
2. 실제 메서드 실행
3. @After Advice 실행
4. @AfterReturning 또는 @AfterThrowing 실행

---

### 2. @After

**설명**: 메서드 실행 **후**에 실행되는 Advice입니다. 정상 종료와 예외 발생 모두에서 실행됩니다.

**특징**:
- finally 블록과 유사한 동작
- 메서드가 정상 종료되든 예외가 발생하든 항상 실행
- 반환값이나 예외 정보에 직접 접근 불가

**사용 예시**:
```java
@After("serviceMethods()")
public void logAfter(JoinPoint joinPoint) {
    System.out.println("메서드 실행 후: " + joinPoint.getSignature().getName());
}
```

**실행 순서**:
1. @Before 실행
2. 실제 메서드 실행
3. **@After 실행** (항상)
4. @AfterReturning 또는 @AfterThrowing 실행

---

### 3. @AfterReturning

**설명**: 메서드가 **정상적으로 반환된 후**에 실행되는 Advice입니다.

**특징**:
- 메서드가 예외 없이 정상 종료된 경우에만 실행
- 반환값에 접근 가능 (`returning` 속성 사용)
- 반환값을 수정할 수 없음 (읽기 전용)

**사용 예시**:
```java
@AfterReturning(pointcut = "serviceMethods()", returning = "result")
public void logAfterReturning(JoinPoint joinPoint, Object result) {
    System.out.println("반환값: " + result);
}
```

**실행 순서**:
1. @Before 실행
2. 실제 메서드 실행
3. @After 실행
4. **@AfterReturning 실행** (정상 종료 시)

---

### 4. @AfterThrowing

**설명**: 메서드에서 **예외가 발생한 후**에 실행되는 Advice입니다.

**특징**:
- 예외가 발생한 경우에만 실행
- 발생한 예외에 접근 가능 (`throwing` 속성 사용)
- 예외를 다시 던질 수 있음

**사용 예시**:
```java
@AfterThrowing(pointcut = "serviceMethods()", throwing = "exception")
public void logAfterThrowing(JoinPoint joinPoint, Exception exception) {
    System.out.println("예외 발생: " + exception.getMessage());
}
```

**실행 순서**:
1. @Before 실행
2. 실제 메서드 실행 (예외 발생)
3. @After 실행
4. **@AfterThrowing 실행** (예외 발생 시)

---

### 5. @Around

**설명**: 메서드 실행 **전후 모두를 제어**할 수 있는 가장 강력한 Advice입니다.

**특징**:
- ProceedingJoinPoint를 사용하여 메서드 실행을 제어
- 메서드 실행 전후 모두에서 로직 실행 가능
- 메서드 실행을 건너뛰거나, 반환값을 수정하거나, 예외를 변환할 수 있음
- 가장 유연하지만 주의해서 사용해야 함

**사용 예시**:
```java
@Around("execution(* com.example.aop.service.UserService.processData(..))")
public Object logAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
    // 실행 전
    long startTime = System.currentTimeMillis();
    
    // 실제 메서드 실행
    Object result = proceedingJoinPoint.proceed();
    
    // 실행 후
    long endTime = System.currentTimeMillis();
    System.out.println("실행 시간: " + (endTime - startTime) + "ms");
    
    return result;
}
```

**실행 순서**:
1. **@Around 시작** (실행 전 로직)
2. @Before 실행
3. 실제 메서드 실행
4. @After 실행
5. @AfterReturning 또는 @AfterThrowing 실행
6. **@Around 종료** (실행 후 로직)

---

## Advice 실행 순서 비교

### 정상 실행 시:
```
@Around (시작)
  ↓
@Before
  ↓
실제 메서드 실행
  ↓
@After
  ↓
@AfterReturning
  ↓
@Around (종료)
```

### 예외 발생 시:
```
@Around (시작)
  ↓
@Before
  ↓
실제 메서드 실행 (예외 발생)
  ↓
@After
  ↓
@AfterThrowing
  ↓
@Around (예외 처리)
```

## Pointcut 표현식

Pointcut은 Advice가 적용될 Join Point를 선택하는 표현식입니다.

### 주요 Pointcut 표현식:

1. **execution**: 메서드 실행 시점
   ```java
   @Pointcut("execution(* com.example.aop.service.*.*(..))")
   ```
   - `*`: 모든 반환 타입
   - `com.example.aop.service.*`: service 패키지의 모든 클래스
   - `.*(..)`: 모든 메서드, 모든 파라미터

2. **within**: 특정 타입 내의 모든 Join Point
   ```java
   @Pointcut("within(com.example.aop.service.*)")
   ```

3. **@annotation**: 특정 어노테이션이 있는 메서드
   ```java
   @Pointcut("@annotation(com.example.aop.annotation.LogExecutionTime)")
   ```

## 어노테이션 기반 AOP

커스텀 어노테이션을 사용하여 특정 메서드에만 AOP를 적용할 수 있습니다. 이 방식은 더 선언적이고 유연합니다.

### 커스텀 어노테이션 예제

#### 1. @LogExecution

메서드 실행 로깅을 위한 어노테이션입니다.

```java
@LogExecution(level = "INFO", description = "사용자 ID로 사용자 정보 조회")
public User getUserById(Long id) {
    // ...
}
```

**특징:**
- `level`: 로그 레벨 설정 (기본값: "INFO")
- `description`: 로그에 포함할 추가 설명

#### 2. @PerformanceMonitor

성능 모니터링을 위한 어노테이션입니다.

```java
@PerformanceMonitor(threshold = 1000, unit = "ms")
public void updateUser(Long id, String name) {
    // ...
}
```

**특징:**
- `threshold`: 경고 임계값 (밀리초)
- `unit`: 성능 측정 단위 (기본값: "ms")
- 실행 시간이 임계값을 초과하면 경고 로그 출력

### 어노테이션 기반 Pointcut

```java
@Around("@annotation(com.example.aop.annotation.LogExecution)")
public Object logExecution(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
    // 어노테이션 정보 가져오기
    MethodSignature signature = (MethodSignature) proceedingJoinPoint.getSignature();
    Method method = signature.getMethod();
    LogExecution logExecution = method.getAnnotation(LogExecution.class);
    
    // 어노테이션 속성 사용
    String level = logExecution.level();
    String description = logExecution.description();
    
    // Advice 로직 실행
    // ...
}
```

### 어노테이션 조합 사용

여러 어노테이션을 동시에 사용할 수 있습니다:

```java
@LogExecution(level = "INFO", description = "새로운 사용자 생성")
@PerformanceMonitor(threshold = 500, unit = "ms")
public User createUser(String name, String email) {
    // 두 개의 Advice가 모두 실행됩니다
}
```

### AOP 실행 순서 결정

여러 Advice가 같은 메서드에 적용될 때 실행 순서는 다음과 같이 결정됩니다:

#### 1. @Order 어노테이션 사용 (권장)

```java
@Order(1)  // 낮은 숫자 = 높은 우선순위 = 먼저 실행
@Around("@annotation(...)")
public Object firstAdvice(...) { ... }

@Order(2)  // 높은 숫자 = 낮은 우선순위 = 나중에 실행
@Around("@annotation(...)")
public Object secondAdvice(...) { ... }
```

**실행 순서:**
- **@Around의 경우**: 외부에서 내부로 실행 (스택 구조)
  ```
  Order 1 (시작) 
    → Order 2 (시작) 
      → 실제 메서드 실행 
    → Order 2 (종료) 
  → Order 1 (종료)
  ```

#### 2. @Order가 없는 경우 (비결정적)

- 클래스 이름 알파벳 순서
- 빈 생성 순서
- 컴파일 순서 등

**⚠️ 주의**: @Order를 명시하지 않으면 실행 순서가 보장되지 않으므로 항상 명시하는 것을 권장합니다.

#### 3. 실제 실행 순서 예제

`createUser()` 메서드에 `@LogExecution`과 `@PerformanceMonitor`가 모두 적용된 경우:

```
1. LoggingAspect.logBefore() [@Before]
2. AnnotationBasedAspect.monitorPerformance() [@Around, Order 1] - 시작
3. AnnotationBasedAspect.logExecution() [@Around, Order 2] - 시작
4. UserService.createUser() [실제 메서드]
5. AnnotationBasedAspect.logExecution() [@Around, Order 2] - 종료
6. AnnotationBasedAspect.monitorPerformance() [@Around, Order 1] - 종료
7. LoggingAspect.logAfter() [@After]
8. LoggingAspect.logAfterReturning() [@AfterReturning]
```

**왜 PerformanceMonitor가 먼저 실행되는가?**
- `@PerformanceMonitor`는 `@Order(1)`로 설정되어 있습니다
- `@LogExecution`은 `@Order(2)`로 설정되어 있습니다
- 낮은 숫자가 먼저 실행되므로 PerformanceMonitor가 먼저 실행됩니다

### 어노테이션 기반 AOP의 장점

1. **선언적 프로그래밍**: 메서드에 어노테이션만 추가하면 AOP가 적용됩니다
2. **명확한 의도 표현**: 어떤 기능이 적용되는지 코드만 봐도 알 수 있습니다
3. **선택적 적용**: 필요한 메서드에만 선택적으로 적용 가능
4. **유연성**: 어노테이션 속성을 통해 동적으로 동작 제어

### 어노테이션 기반 AOP 테스트

#### @LogExecution 테스트
```bash
curl http://localhost:8080/api/users/1
```

#### @PerformanceMonitor 테스트
```bash
curl http://localhost:8080/api/users/1 -X PUT -d "name=김철수"
```

#### 두 어노테이션 조합 테스트
```bash
curl "http://localhost:8080/api/users?name=이영희&email=lee@example.com" -X POST
```

#### 성능 임계값 테스트
```bash
curl "http://localhost:8080/api/users/slow?input=테스트"
```

## 실행 방법

### 1. 프로젝트 빌드
```bash
./gradlew build
```

### 2. 애플리케이션 실행
```bash
./gradlew bootRun
```

또는 IDE에서 `AopApplication` 클래스를 실행

### 3. 테스트 실행
```bash
./gradlew test
```

### 4. Swagger UI 접속

애플리케이션 실행 후 브라우저에서 Swagger UI에 접속할 수 있습니다:

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs (JSON)**: http://localhost:8080/api-docs

Swagger UI에서 모든 API를 테스트하고 AOP 동작을 확인할 수 있습니다.

### 5. API 테스트

애플리케이션 실행 후 다음 API를 호출하여 AOP 동작을 확인할 수 있습니다:

#### 정상 실행 테스트 (Before, After, AfterReturning)
```bash
curl http://localhost:8080/api/users/1
```

#### 예외 발생 테스트 (Before, After, AfterThrowing)
```bash
curl http://localhost:8080/api/users/-1 -X DELETE
```

#### Around 테스트
```bash
curl "http://localhost:8080/api/users/process?data=테스트"
```

#### 어노테이션 기반 AOP 테스트
```bash
# @LogExecution 테스트
curl http://localhost:8080/api/users/1

# @PerformanceMonitor 테스트
curl "http://localhost:8080/api/users/slow?input=테스트"
```

## 로그 확인

각 API 호출 시 콘솔에 다음과 같은 로그가 출력됩니다:

```
========================================
[@Before] 메서드 실행 전
메서드: getUserById
클래스: UserService
파라미터: [1]
========================================
UserService.getUserById 실행: 1
========================================
[@After] 메서드 실행 후 (항상 실행)
메서드: getUserById
========================================
========================================
[@AfterReturning] 메서드 정상 반환 후
메서드: getUserById
반환값: User{id=1, name='홍길동', email='hong@example.com'}
========================================
```

## 주요 의존성

- **Spring Boot Starter Web**: 웹 애플리케이션 개발
- **Spring Boot Starter AOP**: AOP 기능 제공
- **SpringDoc OpenAPI**: Swagger/OpenAPI 문서화 (Spring Boot 3.x 호환)
- **JUnit Jupiter**: 테스트 프레임워크

## 학습 포인트

### Pointcut 표현식 기반 AOP
1. **@Before**: 메서드 실행 전 로직 (파라미터 검증, 로깅 등)
2. **@After**: 메서드 실행 후 정리 작업 (리소스 해제 등)
3. **@AfterReturning**: 정상 반환 후 처리 (결과 로깅, 통계 수집 등)
4. **@AfterThrowing**: 예외 발생 후 처리 (에러 로깅, 알림 등)
5. **@Around**: 가장 강력한 Advice (성능 측정, 트랜잭션 관리 등)

### 어노테이션 기반 AOP
6. **커스텀 어노테이션 생성**: `@Target`, `@Retention` 사용
7. **@annotation Pointcut**: 어노테이션 기반으로 메서드 선택
8. **어노테이션 속성 활용**: 어노테이션의 속성값을 Advice에서 사용
9. **어노테이션 조합**: 여러 어노테이션을 동시에 적용하여 다양한 기능 조합

## 주의사항

1. **@Around 사용 시 주의**: `proceed()`를 호출하지 않으면 원본 메서드가 실행되지 않습니다.
2. **순환 참조 주의**: Aspect가 자기 자신을 호출하는 경우 순환 참조가 발생할 수 있습니다.
3. **프록시 제한**: Spring AOP는 프록시 기반이므로, 같은 클래스 내부 메서드 호출에는 AOP가 적용되지 않습니다.
4. **성능 고려**: 너무 많은 Advice는 성능에 영향을 줄 수 있으므로 신중하게 사용해야 합니다.

## 참고 자료

- [Spring AOP 공식 문서](https://docs.spring.io/spring-framework/docs/current/reference/html/core.html#aop)
- [AspectJ Pointcut 표현식](https://www.eclipse.org/aspectj/doc/released/progguide/semantics-pointcuts.html)
