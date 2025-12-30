package com.yancheng.buddyfinder.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 消息实体类
 * 用户之间的聊天消息或系统通知
 */
@Entity
@Table(name = "messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    /**
     * 消息ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 发送者ID，关联User表（系统消息可为null）
     */
    private Long senderId;

    /**
     * 接收者ID，关联User表
     */
    @Column(nullable = false)
    private Long receiverId;

    /**
     * 关联的找搭子需求ID（可选，用于上下文）
     */
    private Long buddyRequestId;

    /**
     * 消息类型：CHAT-聊天，NOTIFICATION-通知，SYSTEM-系统消息
     */
    @Column(nullable = false, length = 20)
    private String type = "CHAT";

    /**
     * 消息内容
     */
    @Column(nullable = false, length = 2000)
    private String content;

    /**
     * 是否已读
     */
    @Column(nullable = false)
    private Boolean isRead = false;

    /**
     * 创建时间（发送时间）
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 在保存前自动设置创建时间
     */
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}

