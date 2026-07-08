package com.windyc.community.post.service;

import com.windyc.community.post.domain.PostStatistics;
import com.windyc.community.post.dto.PostStatisticsDto;
import com.windyc.community.post.repository.PostStatisticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class PostStatisticsService {
    private final PostStatisticsRepository postStatisticsRepository;

    public PostStatisticsDto initStatistics(Long postId) {
        PostStatistics postStatistics = PostStatistics.builder()
                .postId(postId)
                .commentsCount(0L)
                .viewsCount(0L)
                .likesCount(0L)
                .build();

        postStatisticsRepository.save(postStatistics);
        return PostStatisticsDto.from(postStatistics);
    }
}
