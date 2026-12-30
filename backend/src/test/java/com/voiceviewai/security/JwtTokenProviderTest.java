package com.voiceviewai.security;

import com.voiceviewai.entity.User;
import com.voiceviewai.entity.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenProviderTest {

    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        byte[] keyBytes = new byte[32];
        new SecureRandom().nextBytes(keyBytes);

        JwtProperties properties = new JwtProperties();
        properties.setSecret(Base64.getEncoder().encodeToString(keyBytes));
        properties.setExpirationMs(60_000L);
        tokenProvider = new JwtTokenProvider(properties);
    }

    @Test
    void generatesAndValidatesTokenWithExpectedClaims() {
        User user = User.builder()
                .id(42L)
                .fullName("Ananya Sharma")
                .email("ananya@example.com")
                .passwordHash("hashed")
                .role(Role.USER)
                .active(true)
                .build();

        String token = tokenProvider.generateToken(new CustomUserPrincipal(user));

        assertTrue(tokenProvider.validateToken(token));
        assertEquals("ananya@example.com", tokenProvider.extractEmail(token));
        assertEquals(42L, tokenProvider.extractUserId(token));
    }

    @Test
    void rejectsTamperedToken() {
        assertFalse(tokenProvider.validateToken("invalid.jwt.token"));
    }
}
