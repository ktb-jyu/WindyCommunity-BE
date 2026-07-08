package com.windyc.community.common.config;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CacheHelper {
    private final CacheManager cacheManager;

    public Cache getCache(String name) {
        Cache cache = cacheManager.getCache(name);
        if (cache == null) {
            // 서버 내부 확인용. 500 에러 처리
            throw new IllegalStateException("\"" + name + "\" Cache 설정을 찾을 수 없습니다.");
        }
        return cache;
    }
}
