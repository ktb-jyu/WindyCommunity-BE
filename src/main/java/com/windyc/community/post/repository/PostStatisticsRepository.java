package com.windyc.community.post.repository;

import com.windyc.community.post.domain.PostStatistics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PostStatisticsRepository extends JpaRepository<PostStatistics, Long> {
}
