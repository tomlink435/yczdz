package com.yancheng.buddyfinder.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 测试消息消费者
 * 监听RabbitMQ队列中的消息并处理
 */
@Component
@Slf4j
public class TestMessageConsumer {

    /**
     * 监听测试队列中的消息
     * @RabbitListener 注解表示这是一个消息监听器
     * queues参数指定要监听的队列名称
     */
    @RabbitListener(queues = "test.queue")
    public void handleTestMessage(Map<String, Object> message) {
        log.info("收到测试消息: {}", message);
        
        // 这里可以处理具体的业务逻辑
        // 例如：保存到数据库、发送通知等
        String messageType = (String) message.get("type");
        if ("health_check".equals(messageType)) {
            log.info("健康检查消息处理完成");
        }
    }
}

