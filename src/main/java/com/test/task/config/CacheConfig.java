package com.test.task.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cache configuration for computed crypto statistics.
 */
@Configuration
public class CacheConfig {

    /**
     * Configures a Caffeine cache manager with bounded memory and TTL.
     *
     * @return cache manager
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager manager = new CaffeineCacheManager(
                "cryptoRanges",
                "cryptoStats",
                "dailyBest",
                "supportedSymbols"
        );
        manager.setCaffeine(Caffeine.newBuilder()
                .maximumSize(10_000)
                .expireAfterWrite(Duration.ofMinutes(30)));
        return manager;
    }
}
