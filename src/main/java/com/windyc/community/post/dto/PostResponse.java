package com.windyc.community.post.dto;

import com.windyc.community.user.dto.UserSummary;

public record PostResponse(
        UserSummary author,
        PostDto post
) {
    public static PostResponse of(UserSummary author, PostDto post) {
        return new PostResponse(author, post);
    }
}
