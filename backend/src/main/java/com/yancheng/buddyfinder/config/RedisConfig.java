package com.yancheng.buddyfinder.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

/**
 * Redis配置类
 * 配置Redis模板，用于操作Redis数据库
 */
@Configuration
public class RedisConfig {

    /**
     * 配置RedisTemplate，设置序列化方式
     * @param connectionFactory Redis连接工厂
     * @return 配置好的RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        
        // 设置连接工厂
        template.setConnectionFactory(connectionFactory);
        
        // 使用String序列化器作为key的序列化器
        template.setKeySerializer(new StringRedisSerializer());
        
        // 使用String序列化器作为hash key的序列化器
        template.setHashKeySerializer(new StringRedisSerializer());
        
        // 使用JSON序列化器作为value的序列化器（支持对象序列化）
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        // 使用JSON序列化器作为hash value的序列化器
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        // 初始化模板
        template.afterPropertiesSet();
        
        return template;
    }
}

