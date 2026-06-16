package com.windyc.community.post.dto;

import com.windyc.community.post.domain.PostStatistics;

public record PostStatisticsDto(
        Long likesCount,
        Long viewsCount,
        Long commentsCount
) {
    public static PostStatisticsDto from(PostStatistics postStatistics) {
        return new PostStatisticsDto(postStatistics.getLikesCount(), postStatistics.getViewsCount(), postStatistics.getCommentsCount());
    }
}
