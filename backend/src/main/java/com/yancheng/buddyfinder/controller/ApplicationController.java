package com.yancheng.buddyfinder.controller;

import com.yancheng.buddyfinder.dto.CreateApplicationDTO;
import com.yancheng.buddyfinder.entity.Application;
import com.yancheng.buddyfinder.service.ApplicationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 申请控制器
 * 提供申请的REST API接口
 */
@RestController
@RequestMapping("/api/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;

    /**
     * 申请加入找搭子需求
     * 使用Redis分布式锁防止并发申请导致超员
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createApplication(@Valid @RequestBody CreateApplicationDTO dto) {
        try {
            Application application = applicationService.applyForRequest(
                    dto.getBuddyRequestId(),
                    dto.getApplicantId(),
                    dto.getMessage()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "申请提交成功，等待审核");
            response.put("data", application);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 通过申请
     */
    @PostMapping("/{id}/accept")
    public ResponseEntity<Map<String, Object>> acceptApplication(@PathVariable Long id) {
        try {
            Application application = applicationService.acceptApplication(id);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "申请已通过");
            response.put("data", application);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 拒绝申请
     */
    @PostMapping("/{id}/reject")
    public ResponseEntity<Map<String, Object>> rejectApplication(@PathVariable Long id) {
        try {
            Application application = applicationService.rejectApplication(id);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "申请已拒绝");
            response.put("data", application);

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 获取某个需求的所有申请
     */
    @GetMapping("/request/{requestId}")
    public ResponseEntity<Map<String, Object>> getApplicationsByRequestId(@PathVariable Long requestId) {
        List<Application> applications = applicationService.getApplicationsByRequestId(requestId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", applications);
        response.put("count", applications.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 获取某个用户的所有申请
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getApplicationsByUserId(@PathVariable Long userId) {
        List<Application> applications = applicationService.getApplicationsByApplicantId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("data", applications);
        response.put("count", applications.size());

        return ResponseEntity.ok(response);
    }

    /**
     * 检查用户是否已申请某个需求
     */
    @GetMapping("/check/{requestId}/{applicantId}")
    public ResponseEntity<Map<String, Object>> checkApplication(
            @PathVariable Long requestId,
            @PathVariable Long applicantId) {
        Application application = applicationService.checkApplication(requestId, applicantId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        response.put("hasApplied", application != null);
        if (application != null) {
            response.put("data", application);
        }

        return ResponseEntity.ok(response);
    }

    /**
     * 批量检查用户对多个需求的申请状态
     */
    @PostMapping("/check/batch")
    public ResponseEntity<Map<String, Object>> checkApplicationsBatch(
            @RequestParam Long applicantId,
            @RequestBody List<Long> requestIds) {
        Map<Long, Application> applications = applicationService.checkApplicationsBatch(requestIds, applicantId);

        Map<String, Object> response = new HashMap<>();
        response.put("status", "success");
        
        // 转换为前端需要的格式：Map<需求ID, 申请状态>
        Map<Long, Map<String, Object>> result = new HashMap<>();
        for (Long requestId : requestIds) {
            Application app = applications.get(requestId);
            Map<String, Object> appInfo = new HashMap<>();
            appInfo.put("hasApplied", app != null);
            if (app != null) {
                appInfo.put("status", app.getStatus());
                appInfo.put("applicationId", app.getId());
            }
            result.put(requestId, appInfo);
        }
        response.put("data", result);

        return ResponseEntity.ok(response);
    }
}

