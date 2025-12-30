package com.yancheng.buddyfinder.controller;

import com.yancheng.buddyfinder.service.TestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 测试控制器
 * 提供联通测试接口，验证前后端连接、Redis和RabbitMQ是否正常工作
 */
@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor  // Lombok注解，自动生成构造函数注入依赖
public class TestController {

    private final TestService testService;

    /**
     * 基础联通测试接口
     * 测试前后端基本连接是否正常
     */
    @GetMapping("/ping")
    public ResponseEntity<Map<String, Object>> ping() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "后端服务连接成功！");
        response.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(response);
    }

    /**
     * 完整测试接口
     * 测试Redis和RabbitMQ是否正常工作
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        return ResponseEntity.ok(testService.checkHealth());
    }
}

