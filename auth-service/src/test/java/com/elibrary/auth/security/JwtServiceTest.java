
package com.elibrary.auth.security;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
    }

    @Test
    void shouldGenerateValidToken() {
        String token = jwtService.generateToken("mani", "USER");

        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
    }

    @Test
    void shouldExtractUsername() {
        String token = jwtService.generateToken("mani", "USER");

        assertEquals("mani", jwtService.extractUsername(token));
    }

    @Test
    void shouldExtractRole() {
        String token = jwtService.generateToken("mani", "USER");

        assertEquals("USER", jwtService.extractRole(token));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertFalse(jwtService.isTokenValid("invalid.token.value"));
    }

    @Test
    void shouldRejectEmptyToken() {
        assertFalse(jwtService.isTokenValid(""));
    }
}
