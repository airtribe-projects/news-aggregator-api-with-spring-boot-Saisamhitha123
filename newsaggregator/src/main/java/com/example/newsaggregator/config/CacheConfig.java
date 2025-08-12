package com.example.newsaggregator.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class CacheConfig {

    @Bean
    public CacheManager cacheManager()
    {
        CaffeineCacheManager cacheManager=new CaffeineCacheManager("newsCache");
        cacheManager.setCaffeine(Caffeine.newBuilder().expireAfterWrite(24, TimeUnit.HOURS).maximumSize(1000));
    return cacheManager;
    }

    @CacheEvict
    public void clearCache(){
        System.out.println("News Cache cleared");
    }
}
