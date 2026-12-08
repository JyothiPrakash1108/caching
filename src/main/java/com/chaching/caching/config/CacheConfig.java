package com.chaching.caching.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

@Configuration
public class CacheConfig {
    @Bean
    public ShallowEtagHeaderFilter shallowEtagHeader(){
        return new ShallowEtagHeaderFilter();
    }
}
