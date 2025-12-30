package com.yancheng.buddyfinder.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ配置类
 * 配置消息队列、交换机和消息转换器
 */
@Configuration
public class RabbitMQConfig {

    // 定义队列名称常量
    public static final String TEST_QUEUE = "test.queue";  // 测试队列
    public static final String BUDDY_QUEUE = "buddy.queue";  // 找搭子消息队列

    /**
     * 创建测试队列
     * 队列是RabbitMQ中存储消息的容器
     */
    @Bean
    public Queue testQueue() {
        // 创建持久化队列（服务器重启后队列仍然存在）
        return new Queue(TEST_QUEUE, true);
    }

    /**
     * 创建找搭子消息队列
     */
    @Bean
    public Queue buddyQueue() {
        return new Queue(BUDDY_QUEUE, true);
    }

    /**
     * 配置RabbitTemplate，用于发送消息
     * @param connectionFactory RabbitMQ连接工厂
     * @return 配置好的RabbitTemplate
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        
        // 设置消息转换器，支持JSON格式消息
        template.setMessageConverter(new Jackson2JsonMessageConverter());
        
        return template;
    }

    /**
     * 配置消息监听器容器工厂
     * 用于配置消息消费者的监听行为
     */
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        
        // 设置消息转换器
        factory.setMessageConverter(new Jackson2JsonMessageConverter());
        
        return factory;
    }
}

