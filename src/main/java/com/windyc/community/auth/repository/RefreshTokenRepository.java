package com.windyc.community.auth.repository;

import com.windyc.community.auth.domain.RefreshToken;
import com.windyc.community.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Transactional
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.user = :user AND rt.expireAt < :now")
    int deleteExpiredTokensByUser(User user, LocalDateTime now);

    Optional<RefreshToken> findByUserIdAndToken(Long userId, String token);

    Optional<List<RefreshToken>> findAllByUserOrderByCreatedAtAsc(User user);
}
