package com.windyc.community.post.dto;

import com.windyc.community.post.domain.Post;

import java.time.LocalDateTime;
import java.util.List;

public record PostDto(
        Long id,
        String title,
        String content,
        List<String> imageUrls,
        PostStatisticsDto statistics,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PostDto of(Post post, List<String> imageUrls, PostStatisticsDto statistics) {
        return new PostDto(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                imageUrls,
                statistics,
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}
