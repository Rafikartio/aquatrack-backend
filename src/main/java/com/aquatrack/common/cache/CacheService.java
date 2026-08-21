package com.aquatrack.common.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheService {

    private final CacheManager cacheManager;

    public void evictAuthUserCache(Long userId) {
        evict(userId);
    }

    private void evict(Long key) {
        Objects.requireNonNull(cacheManager.getCache(CacheNames.AUTH_USER)).evict(key);
    }

    private void evict(String name) {
        Objects.requireNonNull(cacheManager.getCache(CacheNames.AUTH_USER)).clear();
    }
}
