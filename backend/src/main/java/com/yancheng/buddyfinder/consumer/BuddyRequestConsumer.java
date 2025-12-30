package com.yancheng.buddyfinder.consumer;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 找搭子需求消息消费者
 * 监听找搭子相关的消息并处理
 */
@Component
@Slf4j
public class BuddyRequestConsumer {

    /**
     * 监听找搭子消息队列
     * 处理新需求发布、申请通过等消息
     */
    @RabbitListener(queues = "buddy.queue")
    public void handleBuddyMessage(Map<String, Object> message) {
        log.info("收到找搭子消息: {}", message);
        
        String messageType = (String) message.get("type");
        
        switch (messageType) {
            case "NEW_BUDDY_REQUEST":
                // 处理新需求发布通知
                handleNewRequestNotification(message);
                break;
            case "NEW_APPLICATION":
                // 处理新申请通知
                handleNewApplication(message);
                break;
            case "APPLICATION_ACCEPTED":
                // 处理申请通过通知
                handleApplicationAccepted(message);
                break;
            default:
                log.warn("未知的消息类型: {}", messageType);
        }
    }

    /**
     * 处理新申请通知
     */
    private void handleNewApplication(Map<String, Object> message) {
        Long applicationId = ((Number) message.get("applicationId")).longValue();
        Long buddyRequestId = ((Number) message.get("buddyRequestId")).longValue();
        Long applicantId = ((Number) message.get("applicantId")).longValue();
        
        log.info("处理新申请通知 - 申请ID: {}, 需求ID: {}, 申请人ID: {}", 
                applicationId, buddyRequestId, applicantId);
        
        // 实际业务逻辑：
        // 1. 通知需求发布者有新申请
        // 2. 发送推送通知
        // 3. 更新未读消息数
    }

    /**
     * 处理新需求发布通知
     * 实际项目中可以：
     * 1. 查找关注该分类的用户
     * 2. 发送推送通知
     * 3. 更新推荐列表
     */
    private void handleNewRequestNotification(Map<String, Object> message) {
        Long requestId = ((Number) message.get("requestId")).longValue();
        String category = (String) message.get("category");
        String title = (String) message.get("title");
        
        log.info("处理新需求发布通知 - 需求ID: {}, 分类: {}, 标题: {}", requestId, category, title);
        
        // 这里可以添加业务逻辑：
        // 1. 查询关注该分类的用户
        // 2. 给这些用户发送通知（推送、短信、邮件等）
        // 3. 更新推荐算法数据
        // 4. 记录到日志系统用于数据分析
    }

    /**
     * 处理申请通过通知
     */
    private void handleApplicationAccepted(Map<String, Object> message) {
        log.info("处理申请通过通知: {}", message);
        // 实际业务逻辑：通知申请人申请已通过
    }
}

