package com.windyc.community.auth.domain;

import com.windyc.community.common.entity.CreatedOnlyEntity;
import com.windyc.community.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Table(name = "user_refresh_tokens",
        indexes = {
                // reissueToken()에서 요청 토큰과 DB 토큰 비교 시 Full Scan으로 인한 성능 저하 방지
                // 토큰 문자열이 길어서 탐색이 오래 걸릴 수 있기 때문에 userId 조회를 우선
                @Index(name = "idx_user_id_token", columnList = "user_id, token")
        })
@Entity
public class RefreshToken extends CreatedOnlyEntity {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private User user;

    @Column(nullable = false, length = 255)
    private String token;

    @Column(nullable = true, length = 255)
    private String userAgent;

    @Column(nullable = true, length = 45)
    private String ipAddress;

    @Column(nullable = false)
    private LocalDateTime expireAt;

    public void rotate(String newToken, String userAgent, String ipAddress, LocalDateTime newExpireAt) {
        this.token = newToken;
        this.userAgent = userAgent;
        this.ipAddress = ipAddress;
        this.expireAt = newExpireAt;
    }
}
