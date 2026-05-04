package com.zqastro.service.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "zq-astro-test-secret-key-must-be-at-least-256-bits");
        ReflectionTestUtils.setField(jwtService, "expiration", 86400000L);
    }

    @Test
    @DisplayName("测试JWT生成")
    void testGenerateToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtService.generateToken(userId, username);

        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    @DisplayName("测试JWT解析用户ID")
    void testGetUserIdFromToken() {
        Long userId = 123L;
        String username = "testuser";

        String token = jwtService.generateToken(userId, username);
        Long extractedUserId = jwtService.getUserIdFromToken(token);

        assertEquals(userId, extractedUserId);
    }

    @Test
    @DisplayName("测试JWT验证 - 有效Token")
    void testValidateTokenWithValidToken() {
        Long userId = 1L;
        String username = "testuser";

        String token = jwtService.generateToken(userId, username);
        boolean isValid = jwtService.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    @DisplayName("测试JWT验证 - 无效Token")
    void testValidateTokenWithInvalidToken() {
        boolean isValid = jwtService.validateToken("invalid-token");
        assertFalse(isValid);
    }

    @Test
    @DisplayName("测试JWT验证 - 空Token")
    void testValidateTokenWithNullToken() {
        boolean isValid = jwtService.validateToken(null);
        assertFalse(isValid);
    }

    @Test
    @DisplayName("测试多用户Token生成")
    void testMultipleUserTokens() {
        String token1 = jwtService.generateToken(1L, "user1");
        String token2 = jwtService.generateToken(2L, "user2");

        assertNotEquals(token1, token2);

        Long userId1 = jwtService.getUserIdFromToken(token1);
        Long userId2 = jwtService.getUserIdFromToken(token2);

        assertEquals(1L, userId1);
        assertEquals(2L, userId2);
    }
}
