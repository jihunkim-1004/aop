package com.example.aop;

import com.example.aop.model.User;
import com.example.aop.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AopTestApplicationTests {

    @Autowired
    private UserService userService;

    /**
     * @Before, @After, @AfterReturning 테스트
     */
    @Test
    void testBeforeAfterAndAfterReturning() {
        System.out.println("\n=== @Before, @After, @AfterReturning 테스트 ===");
        User user = userService.getUserById(1L);
        assertNotNull(user);
        assertEquals(1L, user.getId());
    }

    /**
     * @AfterThrowing 테스트
     */
    @Test
    void testAfterThrowing() {
        System.out.println("\n=== @AfterThrowing 테스트 ===");
        try {
            userService.deleteUser(-1L);
            fail("예외가 발생해야 합니다.");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
    }

    /**
     * @Around 테스트
     */
    @Test
    void testAround() {
        System.out.println("\n=== @Around 테스트 ===");
        String result = userService.processData("테스트 데이터");
        assertNotNull(result);
        assertTrue(result.contains("처리된 데이터"));
    }

    /**
     * 모든 Advice가 함께 동작하는지 테스트
     */
    @Test
    void testAllAdvices() {
        System.out.println("\n=== 모든 Advice 통합 테스트 ===");
        User user = userService.createUser("김철수", "kim@example.com");
        assertNotNull(user);
        assertEquals("김철수", user.getName());
    }
}
