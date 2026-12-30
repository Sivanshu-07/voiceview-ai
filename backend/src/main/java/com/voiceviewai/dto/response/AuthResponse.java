package com.voiceviewai.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class AuthResponse {

    private final String accessToken;
    @Builder.Default
    private final String tokenType = "Bearer";
    private final long expiresInMs;
    private final UserProfileResponse user;
}
