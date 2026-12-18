package com.moshiur.tulydigital.masterdata.config;



import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "items", "codes", "party"
        );

        cacheManager.setCaffeine(Caffeine.newBuilder()
                .initialCapacity(200) // Initial hash table size (reduces rehashing)
                .maximumSize(500)     // Maximum entries per cache
                .expireAfterWrite(2, TimeUnit.HOURS)  // Auto-refresh after write
                .expireAfterAccess(30, TimeUnit.MINUTES) // Remove unused entries
                .recordStats()        // Enable cache statistics
        );

        return cacheManager;
    }

}
