package com.windyc.community.auth.dto;

import com.windyc.community.user.dto.UserSummary;

public record LoginResponse(
        TokenInfo token,
        UserSummary user
) {
    public static LoginResponse of(TokenInfo token, UserSummary user) {
        return new LoginResponse(token, user);
    }
}
