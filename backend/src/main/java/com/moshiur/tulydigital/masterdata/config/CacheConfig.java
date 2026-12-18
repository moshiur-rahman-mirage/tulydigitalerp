package com.moshiur.tulydigital.masterdata.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.moshiur.tulydigital.masterdata.service.PartyService;
import com.moshiur.tulydigital.masterdata.service.ProductService;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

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

    @Component
    public static class CacheWarmup implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CacheWarmup.class);

        private final CacheManager cacheManager;
        @Autowired
        private PartyService partyService;
        @Autowired
        private ProductService productService;
        public CacheWarmup(CacheManager cacheManager) {
            this.cacheManager = cacheManager;
        }

        @Override
        public void run(ApplicationArguments args) {
            // Warm-up is an optimisation: if the database is not ready, start anyway and fill the caches on first use.
            try {
                warmupCache("party", "Customer", partyService.getAllCustomer("Customer"));
                warmupCache("party", "Supplier", partyService.getAllSupplier("Supplier"));
                warmupCache("items", "all", productService.getAllItems());
                log.info("Caches warmed up");
            } catch (RuntimeException e) {
                log.warn("Cache warm-up skipped, caches will load on first use: {}", e.toString());
            }
        }

        private <T> void warmupCache(String cacheName, String key, T data) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                cache.put(key, data); // Store data in the cache
                
            }
        }
    }
}