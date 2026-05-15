package com.yiyuankeyan.cache;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class RedisCacheService {

    private final StringRedisTemplate stringRedisTemplate;
    private final Map<String, LocalCacheEntry> localCache = new ConcurrentHashMap<>();

    public void set(String key, String value, long expireSeconds) {
        long expireAt = System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(Math.max(expireSeconds, 1));
        try {
            stringRedisTemplate.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
            localCache.remove(key);
        } catch (Exception e) {
            localCache.put(key, new LocalCacheEntry(value, expireAt));
            log.warn("Redis set failed, fallback to local cache. key={}, reason={}", key, e.getMessage());
        }
    }

    public String get(String key) {
        try {
            String value = stringRedisTemplate.opsForValue().get(key);
            if (value != null) {
                return value;
            }
        } catch (Exception e) {
            log.warn("Redis get failed, use local fallback. key={}, reason={}", key, e.getMessage());
        }
        return getLocal(key);
    }

    public void delete(String key) {
        try {
            stringRedisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis delete failed, fallback to local cache. key={}, reason={}", key, e.getMessage());
        } finally {
            localCache.remove(key);
        }
    }

    public Set<String> keys(String pattern) {
        try {
            Set<String> keys = stringRedisTemplate.keys(pattern);
            if (keys != null) {
                return keys;
            }
        } catch (Exception e) {
            log.warn("Redis keys failed, fallback to local cache. pattern={}, reason={}", pattern, e.getMessage());
        }
        cleanupExpiredLocal();
        Pattern regex = wildcardToRegex(pattern);
        return localCache.keySet().stream()
                .filter(key -> regex.matcher(key).matches())
                .collect(Collectors.toSet());
    }

    public void deleteKeys(Set<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return;
        }
        try {
            stringRedisTemplate.delete(keys);
        } catch (Exception e) {
            log.warn("Redis batch delete failed, fallback to local cache. size={}, reason={}", keys.size(), e.getMessage());
        } finally {
            keys.forEach(localCache::remove);
        }
    }

    public void clearCurrentDb() {
        try {
            RedisConnectionFactory factory = stringRedisTemplate.getConnectionFactory();
            if (factory != null) {
                try (RedisConnection connection = factory.getConnection()) {
                    connection.serverCommands().flushDb();
                }
            }
        } catch (Exception e) {
            log.warn("Redis flushDb failed, fallback to local cache clear. reason={}", e.getMessage());
        } finally {
            localCache.clear();
        }
    }

    private String getLocal(String key) {
        LocalCacheEntry entry = localCache.get(key);
        if (entry == null) {
            return null;
        }
        if (entry.expireAtMs < System.currentTimeMillis()) {
            localCache.remove(key);
            return null;
        }
        return entry.value;
    }

    private void cleanupExpiredLocal() {
        long now = System.currentTimeMillis();
        localCache.entrySet().removeIf(entry -> entry.getValue().expireAtMs < now);
    }

    private Pattern wildcardToRegex(String wildcardPattern) {
        String pattern = wildcardPattern == null ? "*" : wildcardPattern;
        StringBuilder sb = new StringBuilder("^");
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            if (c == '*') {
                sb.append(".*");
            } else if ("\\.[]{}()+-^$|".indexOf(c) >= 0) {
                sb.append("\\").append(c);
            } else {
                sb.append(c);
            }
        }
        sb.append("$");
        return Pattern.compile(sb.toString());
    }

    private static final class LocalCacheEntry {
        private final String value;
        private final long expireAtMs;

        private LocalCacheEntry(String value, long expireAtMs) {
            this.value = value;
            this.expireAtMs = expireAtMs;
        }
    }
}
