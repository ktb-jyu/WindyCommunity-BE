package com.windyc.community.post.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Table(name = "post_statistics")
@Entity
public class PostStatistics {
    // 락 경합을 없애기 위해 post와 post_statistics는 연관관계를 갖지 않는다.
    @Id
    private Long postId;

    @Column(nullable = false)
    private Long likesCount;

    @Column(nullable = false)
    private Long commentsCount;

    @Column(nullable = false)
    private Long viewsCount;
}
