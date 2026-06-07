package com.windyc.community.common.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.support.SimpleCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableCaching
public class CacheConfig {
    // 현재 API 서버가 1개라는 가정으로 로컬 캐시 사용
    // API 서버를 2개 이상으로 확장하거나 분리할 경우 Redis와 같은 글로벌 캐시로 교체해야 할 수 있다.

    @Bean
    public CacheManager cacheManager() {
        /* CaffeineCacheManager
          - 캐시의 TTL, MaxSize 등 설정이 통일되기 때문에 다른 설정을 하려면 매니저를 여러 개 만들어야 하거나 설정이 복잡하다.
          - 매니저에 등록하지 않은 이름의 캐시를 호출하면 자동 생성된다.
         */
        SimpleCacheManager cacheManager = new SimpleCacheManager();

        List<CaffeineCache> caches = Arrays.stream(CacheType.values())
                .map(cacheType -> new CaffeineCache(
                        cacheType.getCacheName(),
                        Caffeine.newBuilder()
                                .expireAfterWrite(cacheType.getTtl(), cacheType.getTimeUnit())
                                .maximumSize(cacheType.getMaxSize())
                                .build()
                ))
                .toList();

        cacheManager.setCaches(caches);
        return cacheManager;
    }
}
