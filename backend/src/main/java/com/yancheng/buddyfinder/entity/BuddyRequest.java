package com.yancheng.buddyfinder.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 找搭子需求/活动实体类
 * 用户发布的找搭子信息
 */
@Entity
@Table(name = "buddy_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BuddyRequest {

    /**
     * 需求ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 发布者ID，关联用户表
     */
    @Column(nullable = false)
    private Long userId;

    /**
     * 活动标题
     */
    @Column(nullable = false, length = 200)
    private String title;

    /**
     * 活动描述/详情
     */
    @Column(length = 2000)
    private String description;

    /**
     * 活动类型：SPORTS-运动，GAME-游戏，TRAVEL-旅游，FOOD-美食，MOVIE-电影，OTHER-其他
     */
    @Column(nullable = false, length = 20)
    private String category;

    /**
     * 活动地点（盐城市内具体位置）
     */
    @Column(length = 200)
    private String location;

    /**
     * 活动日期
     */
    @Column(nullable = false)
    private LocalDateTime activityTime;

    /**
     * 需要人数（不包括发布者）
     */
    @Column(nullable = false)
    private Integer requiredCount;

    /**
     * 当前已报名人数
     */
    @Column(nullable = false)
    private Integer currentCount = 0;

    /**
     * 性别要求：ALL-不限，M-仅男，F-仅女
     */
    @Column(length = 10)
    private String genderRequirement = "ALL";

    /**
     * 年龄要求（最小年龄）
     */
    private Integer minAge;

    /**
     * 年龄要求（最大年龄）
     */
    private Integer maxAge;

    /**
     * 状态：OPEN-招募中，FULL-已满员，CANCELLED-已取消，COMPLETED-已完成
     */
    @Column(nullable = false, length = 20)
    private String status = "OPEN";

    /**
     * 联系方式（微信/QQ等）
     */
    @Column(length = 100)
    private String contact;

    /**
     * 创建时间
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

