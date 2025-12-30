package com.yancheng.buddyfinder.service;

import com.yancheng.buddyfinder.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 测试服务类
 * 提供Redis和RabbitMQ的测试功能
 */
@Service
@RequiredArgsConstructor
@Slf4j  // Lombok注解，自动生成log对象用于日志记录
public class TestService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate;

    /**
     * 健康检查方法
     * 检查Redis和RabbitMQ的连接状态
     */
    public Map<String, Object> checkHealth() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("timestamp", System.currentTimeMillis());

        // 测试Redis连接
        Map<String, Object> redisStatus = testRedis();
        result.put("redis", redisStatus);

        // 测试RabbitMQ连接
        Map<String, Object> rabbitmqStatus = testRabbitMQ();
        result.put("rabbitmq", rabbitmqStatus);

        return result;
    }

    /**
     * 测试Redis连接和基本操作
     */
    private Map<String, Object> testRedis() {
        Map<String, Object> status = new HashMap<>();
        try {
            // 测试写入Redis
            String testKey = "test:connection";
            String testValue = "Redis连接测试成功！";
            redisTemplate.opsForValue().set(testKey, testValue, 60, TimeUnit.SECONDS);

            // 测试从Redis读取
            Object value = redisTemplate.opsForValue().get(testKey);
            
            if (value != null && value.equals(testValue)) {
                status.put("status", "success");
                status.put("message", "Redis连接正常，读写操作成功");
            } else {
                status.put("status", "error");
                status.put("message", "Redis读写操作异常");
            }
        } catch (Exception e) {
            log.error("Redis测试失败", e);
            status.put("status", "error");
            status.put("message", "Redis连接失败: " + e.getMessage());
        }
        return status;
    }

    /**
     * 测试RabbitMQ连接和消息发送
     */
    private Map<String, Object> testRabbitMQ() {
        Map<String, Object> status = new HashMap<>();
        try {
            // 创建测试消息
            Map<String, Object> testMessage = new HashMap<>();
            testMessage.put("type", "health_check");
            testMessage.put("message", "RabbitMQ连接测试");
            testMessage.put("timestamp", System.currentTimeMillis());

            // 发送消息到测试队列
            rabbitTemplate.convertAndSend(RabbitMQConfig.TEST_QUEUE, testMessage);
            
            status.put("status", "success");
            status.put("message", "RabbitMQ连接正常，消息发送成功");
        } catch (Exception e) {
            log.error("RabbitMQ测试失败", e);
            status.put("status", "error");
            status.put("message", "RabbitMQ连接失败: " + e.getMessage());
        }
        return status;
    }
}

