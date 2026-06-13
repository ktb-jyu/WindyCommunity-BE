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
@Table(name = "user_refresh_tokens")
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
}
