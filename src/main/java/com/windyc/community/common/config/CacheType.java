package com.windyc.community.common.config;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.TimeUnit;

@Getter
@RequiredArgsConstructor
public enum CacheType {

    EMAIL_RESERVATION("emailReservation", 6, TimeUnit.MINUTES, 10000),
    NICKNAME_RESERVATION("nicknameReservation", 6, TimeUnit.MINUTES, 10000);

    private final String cacheName;
    private final long ttl;
    private final TimeUnit timeUnit;
    // 저장 가능한 최대 데이터 개수
    private final long maxSize;
}
