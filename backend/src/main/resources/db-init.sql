-- 盐城找搭子数据库初始化脚本
-- 如果使用 ddl-auto: update，此脚本可选（JPA会自动创建表）
-- 如果使用 ddl-auto: validate 或 none，需要手动执行此脚本

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS buddyfinder DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE buddyfinder;

-- 注意：如果使用 JPA 的 ddl-auto: update，以下表会自动创建，无需手动执行
-- 以下SQL仅供参考，展示表结构

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20) UNIQUE,
    email VARCHAR(100),
    avatar VARCHAR(500),
    gender VARCHAR(1),
    age INT,
    bio VARCHAR(500),
    location VARCHAR(50),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    INDEX idx_username (username),
    INDEX idx_phone (phone),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 找搭子需求表
CREATE TABLE IF NOT EXISTS buddy_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(2000),
    category VARCHAR(20) NOT NULL,
    location VARCHAR(200),
    longitude DECIMAL(10, 7),
    latitude DECIMAL(10, 7),
    activity_time DATETIME NOT NULL,
    required_count INT NOT NULL,
    current_count INT NOT NULL DEFAULT 0,
    gender_requirement VARCHAR(10) DEFAULT 'ALL',
    min_age INT,
    max_age INT,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    contact VARCHAR(100),
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    INDEX idx_user_id (user_id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_activity_time (activity_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 申请表
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    buddy_request_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    message VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    create_time DATETIME NOT NULL,
    update_time DATETIME NOT NULL,
    INDEX idx_buddy_request_id (buddy_request_id),
    INDEX idx_applicant_id (applicant_id),
    INDEX idx_status (status),
    UNIQUE KEY uk_request_applicant (buddy_request_id, applicant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 消息表
CREATE TABLE IF NOT EXISTS messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    sender_id BIGINT,
    receiver_id BIGINT NOT NULL,
    buddy_request_id BIGINT,
    type VARCHAR(20) NOT NULL DEFAULT 'CHAT',
    content VARCHAR(2000) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    create_time DATETIME NOT NULL,
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_sender_id (sender_id),
    INDEX idx_buddy_request_id (buddy_request_id),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

