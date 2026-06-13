package com.windyc.community.user.dto;

import com.windyc.community.user.domain.User;

public record UserSummary(
        Long userId,
        String email,
        String nickname,
        String profileImageUrl
) {
    public static UserSummary from(User user) {
        return new UserSummary(
                user.getId(),
                user.getEmail(),
                user.getNickname(),
                user.getProfileImageUri()
        );
    }
}
