package com.windyc.community.auth.repository;

import com.windyc.community.auth.domain.RefreshToken;
import com.windyc.community.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @Transactional
    @Modifying
    @Query("DELETE FROM RefreshToken rt WHERE rt.user = :user AND rt.expireAt < :now")
    int deleteExpiredTokensByUser(@Param("user") User user, @Param("now") LocalDateTime now);

    // 항상 token.user가 조회되어야 하므로 불필요하게 두 번 조회하지 않고 한 번에 같이 조회
    @Query("SELECT rt FROM RefreshToken rt JOIN FETCH rt.user WHERE rt.user.id= :userId AND rt.token=:token")
    Optional<RefreshToken> findByUserIdAndToken(@Param("userId") Long userId, @Param("token") String token);

    Optional<List<RefreshToken>> findAllByUserOrderByUpdatedAtAsc(User user);
}
