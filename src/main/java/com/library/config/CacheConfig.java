package com.library.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration for application caching.
 * 
 * Uses ConcurrentMap for development; configure Redis or EhCache for production.
 * 
 * @author Library Development Team
 * @version 1.0.0
 * @since 2020-09-15
 */
@Configuration
@EnableCaching
public class CacheConfig {

    public static final String BOOKS_CACHE = "books";
    public static final String USERS_CACHE = "users";
    public static final String AUTHORS_CACHE = "authors";
    public static final String CATEGORIES_CACHE = "categories";
    public static final String PUBLISHERS_CACHE = "publishers";
    public static final String LOANS_CACHE = "loans";
    public static final String DASHBOARD_STATS_CACHE = "dashboardStats";
    public static final String CONFIG_CACHE = "config";

    @Bean
    @Primary
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        cacheManager.setCacheNames(java.util.Arrays.asList(
                BOOKS_CACHE,
                USERS_CACHE,
                AUTHORS_CACHE,
                CATEGORIES_CACHE,
                PUBLISHERS_CACHE,
                LOANS_CACHE,
                DASHBOARD_STATS_CACHE,
                CONFIG_CACHE
        ));
        return cacheManager;
    }

    // For production with Redis:
    // @Bean
    // public CacheManager redisCacheManager(RedisConnectionFactory connectionFactory) {
    //     RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
    //             .entryTtl(Duration.ofMinutes(10))
    //             .disableCachingNullValues();
    //     return RedisCacheManager.builder(connectionFactory)
    //             .cacheDefaults(config)
    //             .build();
    // }
}
// Fix: Shutdown handling
