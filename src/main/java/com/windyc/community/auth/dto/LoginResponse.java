package com.windyc.community.auth.dto;

import com.windyc.community.user.dto.UserSummary;

public record LoginResponse(
        AccessTokenResponse accessToken,
        UserSummary user
) {
    public static LoginResponse of(AccessTokenResponse accessToken, UserSummary user) {
        return new LoginResponse(accessToken, user);
    }
}
