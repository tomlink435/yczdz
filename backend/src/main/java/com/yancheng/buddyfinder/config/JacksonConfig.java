package com.yancheng.buddyfinder.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

/**
 * Jackson配置类
 * 配置JSON序列化，解决LocalDateTime等时间类型的序列化问题
 * 注意：application.yml中已配置write-dates-as-timestamps: false
 */
@Configuration
public class JacksonConfig {

    /**
     * 配置ObjectMapper，支持LocalDateTime等Java 8时间类型的序列化
     * Spring Boot 3.x已自动注册JavaTimeModule，但显式注册更明确
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();
        // 显式注册Java 8时间模块（Spring Boot 3.x已自动注册，但保留以确保兼容性）
        objectMapper.registerModule(new JavaTimeModule());
        return objectMapper;
    }
}

