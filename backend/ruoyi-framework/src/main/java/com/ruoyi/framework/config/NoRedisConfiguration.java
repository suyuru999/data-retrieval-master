package com.ruoyi.framework.config;

import com.ruoyi.common.core.redis.RedisCache;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 当 ruoyi.redis.enabled = false 时，提供内存版 RedisCache，避免依赖外部 Redis 服务。
 */
@Configuration
@ConditionalOnProperty(prefix = "ruoyi.redis", name = "enabled", havingValue = "false")
public class NoRedisConfiguration {

    @Bean
    @Primary
    public RedisCache inMemoryRedisCache() {
        return new InMemoryRedisCache();
    }

    /**
     * 简单内存实现，覆盖 TokenService 所需的方法。
     */
    static class InMemoryRedisCache extends RedisCache {
        private final Map<String, Object> store = new ConcurrentHashMap<>();

        @Override
        public <T> void setCacheObject(final String key, final T value) {
            store.put(key, value);
        }

        @Override
        public <T> void setCacheObject(final String key, final T value, final Integer timeout, final TimeUnit timeUnit) {
            // 忽略过期时间，简单存储
            store.put(key, value);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T getCacheObject(final String key) {
            return (T) store.get(key);
        }

        @Override
        public boolean deleteObject(final String key) {
            return store.remove(key) != null;
        }
    }
}


