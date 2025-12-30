package com.yancheng.buddyfinder.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 申请/匹配实体类
 * 用户申请加入某个找搭子活动
 */
@Entity
@Table(name = "applications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Application {

    /**
     * 申请ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 找搭子需求ID，关联BuddyRequest表
     */
    @Column(nullable = false)
    private Long buddyRequestId;

    /**
     * 申请人ID，关联User表
     */
    @Column(nullable = false)
    private Long applicantId;

    /**
     * 申请留言/自我介绍
     */
    @Column(length = 500)
    private String message;

    /**
     * 申请状态：PENDING-待审核，ACCEPTED-已通过，REJECTED-已拒绝，CANCELLED-已取消
     */
    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    /**
     * 创建时间（申请时间）
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Column(nullable = false)
    private LocalDateTime updateTime;

    /**
     * 在保存前自动设置创建时间和更新时间
     */
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }

    /**
     * 在更新前自动更新时间
     */
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}

