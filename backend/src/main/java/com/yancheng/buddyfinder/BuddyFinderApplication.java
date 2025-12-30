package com.yancheng.buddyfinder;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 盐城找搭子应用主启动类
 * @SpringBootApplication 注解包含了：
 * - @Configuration: 标识这是一个配置类
 * - @EnableAutoConfiguration: 启用Spring Boot自动配置
 * - @ComponentScan: 自动扫描组件
 */
@SpringBootApplication
public class BuddyFinderApplication {

    public static void main(String[] args) {
        // 启动Spring Boot应用
        SpringApplication.run(BuddyFinderApplication.class, args);
        System.out.println("========================================");
        System.out.println("盐城找搭子后端服务启动成功！");
        System.out.println("服务地址: http://localhost:8080");
        System.out.println("========================================");
    }
}

