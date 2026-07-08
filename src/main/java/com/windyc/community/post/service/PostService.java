package com.windyc.community.post.service;

import com.windyc.community.post.domain.Post;
import com.windyc.community.post.dto.PostDto;
import com.windyc.community.post.dto.PostRequest;
import com.windyc.community.post.dto.PostResponse;
import com.windyc.community.post.dto.PostStatisticsDto;
import com.windyc.community.post.repository.PostRepository;
import com.windyc.community.user.domain.User;
import com.windyc.community.user.dto.UserSummary;
import com.windyc.community.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class PostService {

    private final UserService userService;
    private final PostStatisticsService statisticsService;
    private final PostRepository postRepository;

    @Transactional
    public PostResponse post(Long userId, PostRequest request) {
        User user = userService.getUserById(userId);

        Post post = Post.builder()
                .user(user)
                .title(request.title())
                .content(request.content())
                .build();
        postRepository.save(post);

        PostStatisticsDto statisticsDto = statisticsService.initStatistics(post.getId());
        return createPostResponse(post, user, statisticsDto, request.imageUrls());
    }

    private PostResponse createPostResponse(Post post, User user, PostStatisticsDto statisticsDto, List<String> imageUrls) {
        UserSummary author = UserSummary.from(user);
        PostDto postDto = PostDto.of(post, imageUrls, statisticsDto);

        return PostResponse.of(author, postDto);
    }
}
