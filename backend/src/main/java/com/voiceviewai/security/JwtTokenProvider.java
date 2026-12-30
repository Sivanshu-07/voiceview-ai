package com.voiceviewai.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Date;

@Slf4j
@Component
public class JwtTokenProvider {

    private static final int MIN_KEY_BYTES = 32;
    private static final String CLAIM_USER_ID = "uid";
    private static final String CLAIM_ROLE = "role";

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtTokenProvider(JwtProperties properties) {
        this.signingKey = resolveSigningKey(properties.getSecret());
        this.expirationMs = properties.getExpirationMs() > 0
                ? properties.getExpirationMs()
                : 86_400_000L;
    }

    public String generateToken(CustomUserPrincipal principal) {
        Instant now = Instant.now();
        Instant expiry = now.plusMillis(expirationMs);

        return Jwts.builder()
                .subject(principal.getEmail())
                .claim(CLAIM_USER_ID, principal.getId())
                .claim(CLAIM_ROLE, principal.getRole().name())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    public String extractEmail(String token) {
        return parseClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        return parseClaims(token).get(CLAIM_USER_ID, Long.class);
    }

    public boolean validateToken(String token) {
        try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private SecretKey resolveSigningKey(String configuredSecret) {
        if (configuredSecret == null || configuredSecret.isBlank()) {
            log.warn("JWT_SECRET is not set; using an ephemeral in-memory signing key. "
                    + "Configure JWT_SECRET so tokens remain valid across restarts.");
            byte[] randomKey = new byte[MIN_KEY_BYTES];
            new SecureRandom().nextBytes(randomKey);
            return Keys.hmacShaKeyFor(randomKey);
        }

        byte[] keyBytes;
        try {
            byte[] decoded = Decoders.BASE64.decode(configuredSecret.trim());
            keyBytes = decoded.length >= MIN_KEY_BYTES
                    ? decoded
                    : configuredSecret.getBytes(StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            keyBytes = configuredSecret.getBytes(StandardCharsets.UTF_8);
        }

        if (keyBytes.length < MIN_KEY_BYTES) {
            throw new IllegalStateException(
                    "JWT_SECRET must be at least 32 bytes (256 bits) for HS256 signing."
            );
        }
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
