package com.windyc.community.auth.dto;

import java.time.LocalDateTime;

public record TokenInfo(
        String accessToken,
        String refreshToken,
        LocalDateTime accessTokenExpiresAt,
        LocalDateTime refreshTokenExpiresAt
) {
}
