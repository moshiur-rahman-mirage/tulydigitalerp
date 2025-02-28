package com.moshiur.tulydigital.util;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.TimeUnit; // Add this import

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
                "suppliers",
                "customers",
                "items",
                "codes",
                "party"
        );

        cacheManager.setCaffeine(Caffeine.newBuilder()
                .initialCapacity(200) // Initial hash table size (reduces rehashing)
                .maximumSize(500)     // Maximum entries per cache
                .expireAfterWrite(2, TimeUnit.HOURS)  // Auto-refresh after write
                .expireAfterAccess(30, TimeUnit.MINUTES) // Remove unused entries
//                .weakKeys()           // Allow GC of keys not referenced elsewhere
                .recordStats()        // Enable cache statistics

        );

        return cacheManager;
    }
}