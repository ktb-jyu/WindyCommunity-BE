package com.windyc.community.auth.dto;

import java.time.LocalDateTime;

public record AccessTokenResponse(
        String accessToken,
        LocalDateTime accessTokenExpiresAt
) {
    public static AccessTokenResponse of(TokenInfo token) {
        return new AccessTokenResponse(token.accessToken(), token.accessTokenExpiresAt());
    }
}
