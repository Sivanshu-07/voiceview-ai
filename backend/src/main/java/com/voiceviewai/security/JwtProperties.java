package com.voiceviewai.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

    /**
     * Signing secret read from JWT_SECRET environment variable.
     * Accepts a Base64-encoded key or a raw UTF-8 secret of at least 32 bytes.
     */
    private String secret;

    /**
     * Access token lifetime in milliseconds (defaults to 24 hours).
     */
    private long expirationMs = 86_400_000L;
}
