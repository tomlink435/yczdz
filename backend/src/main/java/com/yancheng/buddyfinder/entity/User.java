package com.yancheng.buddyfinder.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 存储用户的基本信息
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * 用户ID，主键，自增
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 用户名，唯一，不能为空
     */
    @Column(unique = true, nullable = false, length = 50)
    private String username;

    /**
     * 密码（实际应该加密存储）
     */
    @Column(nullable = false)
    private String password;

    /**
     * 昵称
     */
    @Column(length = 50)
    private String nickname;

    /**
     * 手机号，唯一
     */
    @Column(unique = true, length = 20)
    private String phone;

    /**
     * 邮箱
     */
    @Column(length = 100)
    private String email;

    /**
     * 头像URL
     */
    @Column(length = 500)
    private String avatar;

    /**
     * 性别：M-男，F-女，O-其他
     */
    @Column(length = 1)
    private String gender;

    /**
     * 年龄
     */
    private Integer age;

    /**
     * 个人简介
     */
    @Column(length = 500)
    private String bio;

    /**
     * 盐城市区位置（如：亭湖区、盐都区等）
     */
    @Column(length = 50)
    private String location;

    /**
     * 账户状态：ACTIVE-活跃，INACTIVE-未激活，BANNED-封禁
     */
    @Column(length = 20)
    private String status = "ACTIVE";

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

